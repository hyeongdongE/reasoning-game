package com.mysterygame.ranking.service;

import com.mysterygame.casefile.service.CaseFileService;
import com.mysterygame.ranking.dto.RankingEntryResponse;
import com.mysterygame.submission.entity.Submission;
import com.mysterygame.submission.repository.SubmissionRepository;
import java.util.List;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;

@Service
public class RankingService {
    private final CaseFileService caseFileService;
    private final SubmissionRepository submissionRepository;

    public RankingService(
        CaseFileService caseFileService,
        SubmissionRepository submissionRepository
    ) {
        this.caseFileService = caseFileService;
        this.submissionRepository = submissionRepository;
    }

    public List<RankingEntryResponse> getRanking(String caseId) {
        caseFileService.getCaseFileOrThrow(caseId);
        List<Submission> submissions =
            submissionRepository.findTop20RankedCorrectByCaseSlug(caseId);

        return IntStream.range(0, submissions.size())
            .mapToObj(index -> {
                Submission submission = submissions.get(index);
                return new RankingEntryResponse(
                    index + 1,
                    submission.getNickname(),
                    submission.getElapsedSeconds(),
                    submission.getUsedQuestionCount(),
                    submission.getUsedHintCount(),
                    submission.getWrongAttemptCount(),
                    submission.getSubmittedAt()
                );
            })
            .toList();
    }
}
