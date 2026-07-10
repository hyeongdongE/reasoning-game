package com.mysterygame.submission.service;

import com.mysterygame.casefile.entity.CaseFile;
import com.mysterygame.casefile.entity.CaseSolution;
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
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.text.Normalizer;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubmissionService {
    private final CaseFileService caseFileService;
    private final PlayerSessionRepository playerSessionRepository;
    private final CaseSolutionRepository caseSolutionRepository;
    private final SubmissionRepository submissionRepository;
    private final ObjectMapper objectMapper;

    public SubmissionService(
        CaseFileService caseFileService,
        PlayerSessionRepository playerSessionRepository,
        CaseSolutionRepository caseSolutionRepository,
        SubmissionRepository submissionRepository,
        ObjectMapper objectMapper
    ) {
        this.caseFileService = caseFileService;
        this.playerSessionRepository = playerSessionRepository;
        this.caseSolutionRepository = caseSolutionRepository;
        this.submissionRepository = submissionRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public SubmitResponse submit(String slug, SubmitRequest request) {
        CaseFile caseFile = caseFileService.getCaseFileOrThrow(slug);
        String playerToken = cleanToken(request.playerToken());
        String nickname = cleanNickname(request.nickname());
        PlayerSession session = playerSessionRepository
            .findByCaseFileSlugAndPlayerToken(slug, playerToken)
            .orElseThrow(() -> new BadRequestException("먼저 닉네임을 입력하고 수사를 시작해 주세요."));
        CaseSolution solution = caseSolutionRepository.findByCaseFileSlug(slug)
            .orElseThrow(() -> new NotFoundException("사건 채점 정보를 찾을 수 없습니다."));

        String culpritText = cleanCulpritText(request.culpritText());
        String motiveText = cleanMotiveText(request.motiveText());
        boolean culpritCorrect = culpritText.equals(solution.getCulpritName());
        boolean motiveCorrect = matchesMotiveKeywordGroups(
            motiveText,
            solution.getMotiveKeywordGroupsJson()
        );
        boolean isCorrect = culpritCorrect && motiveCorrect;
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
            culpritText,
            motiveText,
            culpritCorrect,
            motiveCorrect,
            isCorrect,
            session.getHintUsedCount(),
            session.getUsedQuestionCount(),
            wrongAttemptCount,
            elapsedSeconds,
            isRanked
        );
        submissionRepository.save(submission);

        return new SubmitResponse(
            isCorrect,
            culpritCorrect,
            motiveCorrect,
            elapsedSeconds,
            session.getUsedQuestionCount(),
            isRanked,
            buildMessage(isCorrect)
        );
    }

    private boolean matchesMotiveKeywordGroups(String motiveText, String motiveKeywordGroupsJson) {
        String normalizedMotive = normalizeMotive(motiveText);
        List<List<String>> keywordGroups = parseMotiveKeywordGroups(motiveKeywordGroupsJson);
        if (keywordGroups.isEmpty()) {
            return false;
        }
        return keywordGroups.stream()
            .allMatch(group -> group.stream()
                .map(this::normalizeMotive)
                .filter(keyword -> !keyword.isBlank())
                .anyMatch(normalizedMotive::contains));
    }

    private List<List<String>> parseMotiveKeywordGroups(String motiveKeywordGroupsJson) {
        try {
            return objectMapper.readValue(
                motiveKeywordGroupsJson,
                new TypeReference<List<List<String>>>() {
                }
            );
        } catch (JsonProcessingException exception) {
            throw new NotFoundException("사건 채점 정보를 찾을 수 없습니다.");
        }
    }

    private String normalizeMotive(String value) {
        return Normalizer.normalize(value == null ? "" : value, Normalizer.Form.NFKC)
            .toLowerCase(Locale.ROOT)
            .replaceAll("[\\s\\p{Punct}]+", "");
    }

    private int calculateElapsedSeconds(LocalDateTime startedAt) {
        return Math.max(0, Math.toIntExact(Duration.between(startedAt, LocalDateTime.now()).toSeconds()));
    }

    private String buildMessage(boolean isCorrect) {
        if (isCorrect) {
            return "정답입니다. 사건의 진실에 도달했습니다.";
        }
        return "아직 모든 진실이 맞물리지 않았습니다.";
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

    private String cleanCulpritText(String value) {
        String culpritText = value == null ? "" : value.trim();
        if (culpritText.isBlank()) {
            throw new BadRequestException("범인명을 입력해 주세요.");
        }
        if (culpritText.length() > 100) {
            throw new BadRequestException("범인명은 100자 이하로 입력해 주세요.");
        }
        return culpritText;
    }

    private String cleanMotiveText(String value) {
        String motiveText = value == null ? "" : value.trim();
        if (motiveText.isBlank()) {
            throw new BadRequestException("범행 동기를 입력해 주세요.");
        }
        if (motiveText.length() > 1000) {
            throw new BadRequestException("범행 동기는 1000자 이하로 입력해 주세요.");
        }
        return motiveText;
    }
}
