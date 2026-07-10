package com.mysterygame.investigation.service;

import com.mysterygame.investigation.dto.QuestionClassificationResult;
import com.mysterygame.investigation.model.QuestionType;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class QuestionClassifierService {
    private static final Set<String> DIRECT_ANSWER_KEYWORDS = Set.of(
        "범인누구", "누가범인", "범인이누구", "누굴선택", "누구선택", "정답", "답알려",
        "범행방법뭐", "범행방법", "살해방법", "동기뭐", "동기는", "결정적증거뭐",
        "결정적증거", "범인이야", "범인인가", "culprit", "answer"
    );

    private static final Set<String> JUDGEMENT_KEYWORDS = Set.of(
        "믿을만", "믿어도", "수상", "의심스러", "제일의심", "가장의심", "결정적이야",
        "결정적인가", "거짓말", "거짓이야", "거짓인지", "범인같", "가능성있",
        "맞는말", "틀린말", "말이돼", "말되나", "이상하지", "이상해"
    );

    private static final Set<String> COMPARISON_KEYWORDS = Set.of(
        "비교", "대조", "차이", "일치", "맞아", "같아", "다른", "상충", "서로",
        "기록이랑", "진술이랑", "cctv와", "cctv랑", "출입기록과", "출입기록이랑"
    );

    private static final Set<String> MATERIAL_KEYWORDS = Set.of(
        "기록", "자료", "보여줘", "알려줘", "확인", "조사", "진술", "cctv", "소지품",
        "커피머신", "출입", "결제", "전원", "로그", "통화", "문자", "좌석", "현장",
        "피해자", "박도윤", "김서윤", "오재민", "이마리", "최기범", "목록", "정보"
    );

    public QuestionClassificationResult classify(String question) {
        String normalized = normalize(question);
        if (normalized.isBlank()) {
            return new QuestionClassificationResult(QuestionType.UNKNOWN, "empty question");
        }

        if (containsAny(normalized, DIRECT_ANSWER_KEYWORDS)) {
            return new QuestionClassificationResult(QuestionType.DIRECT_ANSWER_REQUEST, "direct answer keyword");
        }

        if (containsAny(normalized, JUDGEMENT_KEYWORDS)) {
            return new QuestionClassificationResult(QuestionType.JUDGEMENT_REQUEST, "judgement keyword");
        }

        if (normalized.contains("알리바이") && containsAny(normalized, Set.of("믿", "맞", "가능", "수상", "의심"))) {
            return new QuestionClassificationResult(QuestionType.JUDGEMENT_REQUEST, "alibi judgement phrase");
        }

        if (containsAny(normalized, COMPARISON_KEYWORDS)) {
            return new QuestionClassificationResult(QuestionType.COMPARISON_REQUEST, "comparison keyword");
        }

        if (containsAny(normalized, MATERIAL_KEYWORDS)) {
            return new QuestionClassificationResult(QuestionType.MATERIAL_REQUEST, "material keyword");
        }

        return new QuestionClassificationResult(QuestionType.UNKNOWN, "no matching rule");
    }

    private boolean containsAny(String value, Set<String> keywords) {
        for (String keyword : keywords) {
            if (value.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private String normalize(String value) {
        return Normalizer.normalize(value == null ? "" : value, Normalizer.Form.NFKC)
            .toLowerCase(Locale.ROOT)
            .replaceAll("[\\s\\p{Punct}]+", "");
    }
}
