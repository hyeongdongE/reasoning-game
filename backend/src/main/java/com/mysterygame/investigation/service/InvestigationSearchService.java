package com.mysterygame.investigation.service;

import com.mysterygame.casefile.entity.CaseFile;
import com.mysterygame.investigation.dto.InvestigationSearchResult;
import com.mysterygame.investigation.entity.InvestigationItem;
import com.mysterygame.investigation.entity.InvestigationQuestionExample;
import com.mysterygame.investigation.model.QuestionType;
import com.mysterygame.investigation.repository.InvestigationItemRepository;
import com.mysterygame.investigation.repository.InvestigationQuestionExampleRepository;
import java.text.Normalizer;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InvestigationSearchService {
    private static final Pattern TOKEN_SPLIT_PATTERN = Pattern.compile("[^\\p{IsAlphabetic}\\p{IsDigit}가-힣]+");
    private static final Set<String> STOP_WORDS = Set.of(
        "그", "이", "저", "좀", "자료", "기록", "정보", "알려줘", "보여줘", "확인", "조회",
        "무엇", "뭐", "어떤", "있어", "있나요", "해주세요", "해줘", "please"
    );
    private static final String NOT_FOUND_MESSAGE =
        "현재 확보된 조사 기록에서 직접 확인하기 어렵습니다. 확인할 자료 종류를 더 구체적으로 지정해 주세요.";

    private final InvestigationItemRepository investigationItemRepository;
    private final InvestigationQuestionExampleRepository investigationQuestionExampleRepository;

    public InvestigationSearchService(
        InvestigationItemRepository investigationItemRepository,
        InvestigationQuestionExampleRepository investigationQuestionExampleRepository
    ) {
        this.investigationItemRepository = investigationItemRepository;
        this.investigationQuestionExampleRepository = investigationQuestionExampleRepository;
    }

    @Transactional(readOnly = true)
    public InvestigationSearchResult search(CaseFile caseFile, String question, QuestionType questionType) {
        if (questionType == QuestionType.JUDGEMENT_REQUEST || questionType == QuestionType.DIRECT_ANSWER_REQUEST) {
            throw new IllegalArgumentException("Blocked question types must not reach investigation search.");
        }

        List<String> tokens = tokenize(question);
        if (tokens.isEmpty()) {
            return InvestigationSearchResult.notFound(NOT_FOUND_MESSAGE);
        }

        List<InvestigationItem> items =
            investigationItemRepository.findByCaseFileSlugOrderBySortOrderAsc(caseFile.getSlug());
        Map<Long, List<String>> examplesByItemId = loadExamplesByItemId(caseFile.getSlug());
        List<ScoredItem> scoredItems = items.stream()
            .map(item -> new ScoredItem(item, score(item, examplesByItemId.getOrDefault(item.getId(), List.of()), question, tokens, questionType)))
            .filter(scored -> scored.score() >= 5)
            .sorted(Comparator
                .comparingInt(ScoredItem::score).reversed()
                .thenComparing(scored -> scored.item().getSortOrder()))
            .toList();

        if (scoredItems.isEmpty()) {
            return InvestigationSearchResult.notFound(NOT_FOUND_MESSAGE);
        }

        int resultCount = determineResultCount(scoredItems, question, questionType);
        if (resultCount == 0) {
            return InvestigationSearchResult.notFound(NOT_FOUND_MESSAGE);
        }
        List<InvestigationItem> matchedItems = scoredItems.stream()
            .limit(resultCount)
            .map(ScoredItem::item)
            .toList();

        return new InvestigationSearchResult(
            true,
            buildAnswer(matchedItems, questionType),
            matchedItems
        );
    }

    private Map<Long, List<String>> loadExamplesByItemId(String slug) {
        return investigationQuestionExampleRepository.findByInvestigationItemCaseFileSlug(slug).stream()
            .collect(Collectors.groupingBy(
                example -> example.getInvestigationItem().getId(),
                LinkedHashMap::new,
                Collectors.mapping(InvestigationQuestionExample::getExampleQuestion, Collectors.toList())
            ));
    }

    private int determineResultCount(List<ScoredItem> scoredItems, String question, QuestionType questionType) {
        int topScore = scoredItems.get(0).score();
        if (topScore < 8) {
            return 0;
        }
        if (questionType == QuestionType.COMPARISON_REQUEST) {
            return Math.min(3, scoredItems.size());
        }
        if (looksComplex(question) && scoredItems.size() > 1) {
            return Math.min(3, scoredItems.size());
        }
        if (topScore >= 18) {
            return 1;
        }
        return Math.min(2, scoredItems.size());
    }

    private boolean looksComplex(String question) {
        String normalized = normalize(question);
        return normalized.contains("그리고")
            || normalized.contains("이랑")
            || normalized.contains("랑")
            || normalized.contains("비교")
            || normalized.contains("대조");
    }

    private int score(
        InvestigationItem item,
        List<String> examples,
        String question,
        List<String> tokens,
        QuestionType questionType
    ) {
        String normalizedQuestion = normalize(question);
        String target = normalize(item.getTarget());
        String title = normalize(item.getTitle());
        String category = normalize(item.getCategory());
        List<String> keywordTokens = tokenize(item.getKeywords());
        int score = 0;

        if (!target.isBlank() && normalizedQuestion.contains(target)) {
            score += 12;
        }

        for (String token : tokenize(item.getTitle())) {
            if (normalizedQuestion.contains(token)) {
                score += 4;
            }
        }

        for (String keyword : keywordTokens) {
            if (normalizedQuestion.contains(keyword)) {
                score += 3;
            }
        }

        for (String token : tokens) {
            if (target.contains(token)) {
                score += 4;
            }
            if (title.contains(token)) {
                score += 3;
            }
        }

        score += scoreExamples(examples, normalizedQuestion, tokens);
        score += scoreCategory(category, questionType);

        return score;
    }

    private int scoreExamples(List<String> examples, String normalizedQuestion, List<String> questionTokens) {
        int bestScore = 0;
        for (String example : examples) {
            String normalizedExample = normalize(example);
            int score = 0;
            if (normalizedQuestion.equals(normalizedExample)) {
                score += 18;
            } else if (normalizedQuestion.contains(normalizedExample) || normalizedExample.contains(normalizedQuestion)) {
                score += 10;
            }
            for (String token : questionTokens) {
                if (normalizedExample.contains(token)) {
                    score += 2;
                }
            }
            bestScore = Math.max(bestScore, score);
        }
        return bestScore;
    }

    private int scoreCategory(String category, QuestionType questionType) {
        if (questionType == QuestionType.COMPARISON_REQUEST && category.equals("COMPARISON")) {
            return 10;
        }
        if (questionType == QuestionType.MATERIAL_REQUEST && !category.equals("COMPARISON")) {
            return 2;
        }
        return 0;
    }

    private String buildAnswer(List<InvestigationItem> items, QuestionType questionType) {
        if (items.isEmpty()) {
            return NOT_FOUND_MESSAGE;
        }
        if (items.size() == 1) {
            return sanitizeAnswer(items.get(0).getAnswer());
        }

        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < items.size(); index++) {
            builder
                .append(index + 1)
                .append(". ")
                .append(sanitizeAnswer(items.get(index).getAnswer()));
            if (index < items.size() - 1) {
                builder.append("\n\n");
            }
        }
        if (questionType == QuestionType.COMPARISON_REQUEST) {
            builder.append("\n\n두 자료의 의미는 직접 판단해야 합니다.");
        }
        return builder.toString();
    }

    private String sanitizeAnswer(String answer) {
        return answer
            .replace("범인", "관련 인물")
            .replace("정답", "제출 항목")
            .replace("결정적", "중요")
            .replace("수상", "특이")
            .replace("거짓말", "진술 불일치")
            .replace("거짓", "불일치");
    }

    private List<String> tokenize(String value) {
        return TOKEN_SPLIT_PATTERN.splitAsStream(normalize(value))
            .map(String::trim)
            .filter(token -> token.length() >= 2)
            .filter(token -> !STOP_WORDS.contains(token))
            .distinct()
            .toList();
    }

    private String normalize(String value) {
        return Normalizer.normalize(value == null ? "" : value, Normalizer.Form.NFKC)
            .toLowerCase(Locale.ROOT)
            .replaceAll("[\\s\\p{Punct}]+", "");
    }

    private record ScoredItem(
        InvestigationItem item,
        int score
    ) {
    }
}
