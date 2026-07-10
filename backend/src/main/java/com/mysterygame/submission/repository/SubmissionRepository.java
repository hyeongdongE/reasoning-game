package com.mysterygame.submission.repository;

import com.mysterygame.submission.entity.Submission;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    Optional<Submission> findByCaseFileSlugAndPlayerToken(String slug, String playerToken);

    boolean existsByCaseFileSlugAndPlayerTokenAndIsRankedTrue(String slug, String playerToken);

    long countByCaseFileSlugAndPlayerTokenAndIsCorrectFalse(String slug, String playerToken);

    void deleteByCaseFileSlug(String slug);

    @Query("""
        select submission
        from Submission submission
        where submission.caseFile.slug = :slug
          and submission.isCorrect = true
          and submission.isRanked = true
        order by submission.elapsedSeconds asc,
          submission.usedQuestionCount asc,
          submission.usedHintCount asc,
          submission.wrongAttemptCount asc,
          submission.submittedAt asc
        limit 20
        """)
    List<Submission> findTop20RankedCorrectByCaseSlug(@Param("slug") String slug);
}
