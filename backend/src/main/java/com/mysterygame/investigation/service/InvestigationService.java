package com.mysterygame.investigation.service;

import com.mysterygame.casefile.entity.CaseFile;
import com.mysterygame.casefile.service.CaseFileService;
import com.mysterygame.common.exception.BadRequestException;
import com.mysterygame.investigation.dto.AskMatchedItemResponse;
import com.mysterygame.investigation.dto.AskQuestionResponse;
import com.mysterygame.investigation.dto.InvestigationAnswerResponse;
import com.mysterygame.investigation.dto.InvestigationItemResponse;
import com.mysterygame.investigation.dto.InvestigationQuestionRequest;
import com.mysterygame.investigation.dto.InvestigationSearchResult;
import com.mysterygame.investigation.dto.QuestionClassificationResult;
import com.mysterygame.investigation.entity.InvestigationItem;
import com.mysterygame.investigation.entity.PlayerQuestion;
import com.mysterygame.investigation.model.QuestionType;
import com.mysterygame.investigation.repository.PlayerQuestionRepository;
import com.mysterygame.player.entity.PlayerSession;
import com.mysterygame.player.repository.PlayerSessionRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InvestigationService {
    private static final String DIRECT_ANSWER_BLOCKED_MESSAGE =
        "정답은 직접 추리해야 합니다. 필요한 수사 자료를 질문해 확인할 수 있습니다.";
    private static final String JUDGEMENT_BLOCKED_MESSAGE =
        "그 판단은 직접 내려야 합니다. 관련 자료를 조회하려면 진술, 출입 기록, CCTV 기록, 시간표 중 하나를 선택해 주세요.";
    private static final String UNKNOWN_ANSWER_MESSAGE =
        "현재 확보된 조사 기록에서 해당 내용을 직접 확인하기 어렵습니다. 확인할 자료 종류를 더 구체적으로 지정해 주세요.";

    private final CaseFileService caseFileService;
    private final QuestionClassifierService questionClassifierService;
    private final InvestigationSearchService investigationSearchService;
    private final PlayerQuestionRepository playerQuestionRepository;
    private final PlayerSessionRepository playerSessionRepository;

    public InvestigationService(
        CaseFileService caseFileService,
        QuestionClassifierService questionClassifierService,
        InvestigationSearchService investigationSearchService,
        PlayerQuestionRepository playerQuestionRepository,
        PlayerSessionRepository playerSessionRepository
    ) {
        this.caseFileService = caseFileService;
        this.questionClassifierService = questionClassifierService;
        this.investigationSearchService = investigationSearchService;
        this.playerQuestionRepository = playerQuestionRepository;
        this.playerSessionRepository = playerSessionRepository;
    }

    @Transactional
    public AskQuestionResponse askQuestion(String slug, InvestigationQuestionRequest request) {
        AskProcessingResult result = processAsk(slug, request);
        return new AskQuestionResponse(
            result.answer(),
            result.questionType().name(),
            result.consumedQuestion(),
            result.session().getUsedQuestionCount(),
            result.session().getQuestionLimit(),
            result.matchedItems().stream()
                .map(this::toMatchedItemResponse)
                .toList()
        );
    }

    @Transactional
    public InvestigationAnswerResponse ask(String slug, InvestigationQuestionRequest request) {
        AskProcessingResult result = processAsk(slug, request);
        return new InvestigationAnswerResponse(
            result.questionType().name(),
            result.questionType() == QuestionType.DIRECT_ANSWER_REQUEST
                || result.questionType() == QuestionType.JUDGEMENT_REQUEST,
            result.answer(),
            result.matchedItems().stream()
                .map(this::toItemResponse)
                .toList(),
            result.session().getUsedQuestionCount()
        );
    }

    private AskProcessingResult processAsk(String slug, InvestigationQuestionRequest request) {
        CaseFile caseFile = caseFileService.getCaseFileOrThrow(slug);
        String playerToken = cleanToken(request.playerToken());
        String question = cleanQuestion(request.question());
        PlayerSession session = playerSessionRepository
            .findByCaseFileSlugAndPlayerToken(slug, playerToken)
            .orElseThrow(() -> new BadRequestException("먼저 닉네임을 입력하고 수사를 시작해 주세요."));

        QuestionClassificationResult classification = questionClassifierService.classify(question);
        QuestionType questionType = classification.questionType();

        if (questionType == QuestionType.DIRECT_ANSWER_REQUEST || questionType == QuestionType.JUDGEMENT_REQUEST) {
            String answer = blockedAnswer(questionType);
            savePlayerQuestion(caseFile, session, question, questionType, List.of(), answer, false);
            return new AskProcessingResult(answer, questionType, false, session, List.of());
        }

        if (questionType == QuestionType.UNKNOWN) {
            savePlayerQuestion(caseFile, session, question, questionType, List.of(), UNKNOWN_ANSWER_MESSAGE, false);
            return new AskProcessingResult(UNKNOWN_ANSWER_MESSAGE, questionType, false, session, List.of());
        }

        assertQuestionLimit(session);
        InvestigationSearchResult searchResult =
            investigationSearchService.search(caseFile, question, questionType);
        List<InvestigationItem> matchedItems = searchResult.found() ? searchResult.items() : List.of();

        savePlayerQuestion(caseFile, session, question, questionType, matchedItems, searchResult.answer(), true);
        session.incrementUsedQuestionCount();

        return new AskProcessingResult(
            searchResult.answer(),
            questionType,
            true,
            session,
            matchedItems
        );
    }

    private AskMatchedItemResponse toMatchedItemResponse(InvestigationItem item) {
        return new AskMatchedItemResponse(
            item.getId(),
            item.getTitle(),
            item.getCategory(),
            item.getTarget()
        );
    }

    private InvestigationItemResponse toItemResponse(InvestigationItem item) {
        return new InvestigationItemResponse(
            item.getCategory(),
            item.getTarget(),
            item.getTitle(),
            item.getAnswer(),
            item.getImportance(),
            item.getSpoilerLevel(),
            item.getJudgementRisk()
        );
    }

    private void savePlayerQuestion(
        CaseFile caseFile,
        PlayerSession session,
        String question,
        QuestionType questionType,
        List<InvestigationItem> matchedItems,
        String answer,
        boolean consumedQuestion
    ) {
        String matchedItemIds = matchedItems.stream()
            .map(InvestigationItem::getId)
            .map(String::valueOf)
            .collect(Collectors.joining(","));
        playerQuestionRepository.save(new PlayerQuestion(
            caseFile,
            session.getPlayerToken(),
            session.getNickname(),
            question,
            questionType.name(),
            matchedItemIds,
            answer,
            consumedQuestion
        ));
    }

    private void assertQuestionLimit(PlayerSession session) {
        int limit = session.getQuestionLimit() == null
            ? PlayerSession.DEFAULT_QUESTION_LIMIT
            : session.getQuestionLimit();
        if (session.getUsedQuestionCount() >= limit) {
            throw new BadRequestException("사용 가능한 질문 수를 모두 사용했습니다.");
        }
    }

    private String blockedAnswer(QuestionType questionType) {
        if (questionType == QuestionType.DIRECT_ANSWER_REQUEST) {
            return DIRECT_ANSWER_BLOCKED_MESSAGE;
        }
        return JUDGEMENT_BLOCKED_MESSAGE;
    }

    private String cleanToken(String value) {
        String token = value == null ? "" : value.trim();
        if (token.isBlank()) {
            throw new BadRequestException("playerToken은 필수입니다.");
        }
        return token;
    }

    private String cleanQuestion(String value) {
        String question = value == null ? "" : value.trim().replaceAll("\\s+", " ");
        if (question.isBlank()) {
            throw new BadRequestException("질문은 필수입니다.");
        }
        if (question.length() > 200) {
            throw new BadRequestException("질문은 200자 이하로 입력해 주세요.");
        }
        return question;
    }

    private record AskProcessingResult(
        String answer,
        QuestionType questionType,
        boolean consumedQuestion,
        PlayerSession session,
        List<InvestigationItem> matchedItems
    ) {
    }
}
