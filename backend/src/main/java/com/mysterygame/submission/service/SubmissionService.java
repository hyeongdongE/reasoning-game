package com.mysterygame.submission.service;

import com.mysterygame.casefile.entity.CaseFile;
import com.mysterygame.casefile.entity.CaseSolution;
import com.mysterygame.casefile.repository.AnswerOptionRepository;
import com.mysterygame.casefile.repository.CaseSolutionRepository;
import com.mysterygame.casefile.service.CaseFileService;
import com.mysterygame.common.exception.BadRequestException;
import com.mysterygame.common.exception.NotFoundException;
import com.mysterygame.player.entity.PlayerSession;
import com.mysterygame.player.repository.PlayerSessionRepository;
import com.mysterygame.submission.dto.SubmitRequest;
import com.mysterygame.submission.dto.SubmitResponse;
import com.mysterygame.submission.entity.Submission;
import com.mysterygame.submission.repository.SubmissionRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubmissionService {
    private final CaseFileService caseFileService;
    private final PlayerSessionRepository playerSessionRepository;
    private final CaseSolutionRepository caseSolutionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final SubmissionRepository submissionRepository;

    public SubmissionService(
        CaseFileService caseFileService,
        PlayerSessionRepository playerSessionRepository,
        CaseSolutionRepository caseSolutionRepository,
        AnswerOptionRepository answerOptionRepository,
        SubmissionRepository submissionRepository
    ) {
        this.caseFileService = caseFileService;
        this.playerSessionRepository = playerSessionRepository;
        this.caseSolutionRepository = caseSolutionRepository;
        this.answerOptionRepository = answerOptionRepository;
        this.submissionRepository = submissionRepository;
    }

    @Transactional
    public SubmitResponse submit(String slug, SubmitRequest request) {
        CaseFile caseFile = caseFileService.getCaseFileOrThrow(slug);
        String playerToken = cleanToken(request.playerToken());
        String nickname = cleanNickname(request.nickname());
        PlayerSession session = playerSessionRepository
            .findByCaseFileSlugAndPlayerToken(slug, playerToken)
            .orElseThrow(() -> new BadRequestException("먼저 추리를 시작해 주세요."));
        CaseSolution solution = caseSolutionRepository.findByCaseFileSlug(slug)
            .orElseThrow(() -> new NotFoundException("사건 정답 정보를 찾을 수 없습니다."));

        validateAnswerOption(caseFile, request.culpritOptionId(), "culprit");
        validateAnswerOption(caseFile, request.methodOptionId(), "method");
        validateAnswerOption(caseFile, request.motiveOptionId(), "motive");
        validateAnswerOption(caseFile, request.evidenceOptionId(), "evidence");

        boolean isCorrect = isCorrect(request, solution);
        boolean hasRankedSubmission =
            submissionRepository.existsByCaseFileSlugAndPlayerTokenAndIsRankedTrue(slug, playerToken);
        boolean isRanked = !hasRankedSubmission;
        int elapsedSeconds = calculateElapsedSeconds(session.getStartedAt());
        int previousWrongAttempts = Math.toIntExact(
            submissionRepository.countByCaseFileSlugAndPlayerTokenAndIsCorrectFalse(slug, playerToken)
        );
        int wrongAttemptCount = isCorrect ? previousWrongAttempts : previousWrongAttempts + 1;

        Submission submission = new Submission(
            caseFile,
            playerToken,
            nickname,
            request.culpritOptionId(),
            request.methodOptionId(),
            request.motiveOptionId(),
            request.evidenceOptionId(),
            isCorrect,
            request.usedHintCount(),
            wrongAttemptCount,
            elapsedSeconds,
            isRanked
        );
        submissionRepository.save(submission);

        return new SubmitResponse(
            isCorrect,
            elapsedSeconds,
            isRanked,
            buildMessage(isCorrect, isRanked)
        );
    }

    private void validateAnswerOption(CaseFile caseFile, Long optionId, String category) {
        answerOptionRepository.findByIdAndCaseFileAndCategory(optionId, caseFile, category)
            .orElseThrow(() -> new BadRequestException("선택지가 사건 또는 항목과 일치하지 않습니다."));
    }

    private boolean isCorrect(SubmitRequest request, CaseSolution solution) {
        return request.culpritOptionId().equals(solution.getCulpritOptionId())
            && request.methodOptionId().equals(solution.getMethodOptionId())
            && request.motiveOptionId().equals(solution.getMotiveOptionId())
            && request.evidenceOptionId().equals(solution.getEvidenceOptionId());
    }

    private int calculateElapsedSeconds(LocalDateTime startedAt) {
        return Math.max(0, Math.toIntExact(Duration.between(startedAt, LocalDateTime.now()).toSeconds()));
    }

    private String buildMessage(boolean isCorrect, boolean isRanked) {
        if (isCorrect && isRanked) {
            return "정답입니다. 랭킹에 기록되었습니다.";
        }
        if (isCorrect) {
            return "정답입니다. 이미 랭킹 반영 제출이 있어 이번 제출은 랭킹에 반영되지 않습니다.";
        }
        if (isRanked) {
            return "오답입니다. 첫 제출로 기록되었습니다.";
        }
        return "오답입니다. 이번 제출은 랭킹에 반영되지 않습니다.";
    }

    private String cleanToken(String value) {
        String token = value == null ? "" : value.trim();
        if (token.isBlank()) {
            throw new BadRequestException("playerToken은 필수입니다.");
        }
        return token;
    }

    private String cleanNickname(String value) {
        String nickname = value == null ? "" : value.trim().replaceAll("\\s+", " ");
        if (nickname.length() < 2 || nickname.length() > 12) {
            throw new BadRequestException("닉네임은 2자 이상 12자 이하로 입력해 주세요.");
        }
        return nickname;
    }
}
