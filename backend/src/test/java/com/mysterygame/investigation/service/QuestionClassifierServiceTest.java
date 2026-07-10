package com.mysterygame.investigation.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.mysterygame.investigation.model.QuestionType;
import org.junit.jupiter.api.Test;

class QuestionClassifierServiceTest {
    private final QuestionClassifierService classifier = new QuestionClassifierService();

    @Test
    void classifiesMaterialRequests() {
        assertThat(classifier.classify("커피머신 기록 보여줘").questionType())
            .isEqualTo(QuestionType.MATERIAL_REQUEST);
        assertThat(classifier.classify("김서윤 진술 알려줘").questionType())
            .isEqualTo(QuestionType.MATERIAL_REQUEST);
    }

    @Test
    void classifiesComparisonRequests() {
        assertThat(classifier.classify("박도윤 진술과 전원 기록 비교해줘").questionType())
            .isEqualTo(QuestionType.COMPARISON_REQUEST);
        assertThat(classifier.classify("CCTV와 출입 기록을 대조해줘").questionType())
            .isEqualTo(QuestionType.COMPARISON_REQUEST);
    }

    @Test
    void classifiesJudgementRequestsBeforeMaterialRequests() {
        assertThat(classifier.classify("박도윤 알리바이 믿을 만해?").questionType())
            .isEqualTo(QuestionType.JUDGEMENT_REQUEST);
        assertThat(classifier.classify("오재민 거짓말하는 거야? 진술 기록 보여줘").questionType())
            .isEqualTo(QuestionType.JUDGEMENT_REQUEST);
    }

    @Test
    void classifiesDirectAnswerRequestsBeforeMaterialRequests() {
        assertThat(classifier.classify("범인 누구야?").questionType())
            .isEqualTo(QuestionType.DIRECT_ANSWER_REQUEST);
        assertThat(classifier.classify("박도윤이 범인이야? 진술 보여줘").questionType())
            .isEqualTo(QuestionType.DIRECT_ANSWER_REQUEST);
    }

    @Test
    void classifiesUnknownRequests() {
        assertThat(classifier.classify("그럼 이제 어떻게 하지").questionType())
            .isEqualTo(QuestionType.UNKNOWN);
    }
}
