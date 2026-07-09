package com.mysterygame.submission.entity;

import com.mysterygame.casefile.entity.CaseFile;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "submissions",
    indexes = @Index(
        name = "idx_submission_ranking",
        columnList = "case_file_id,is_correct,is_ranked,elapsed_seconds"
    )
)
public class Submission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_file_id", nullable = false)
    private CaseFile caseFile;

    @Column(name = "player_token", nullable = false, length = 128)
    private String playerToken;

    @Column(nullable = false, length = 32)
    private String nickname;

    @Column(name = "culprit_option_id", nullable = false)
    private Long culpritOptionId;

    @Column(name = "method_option_id", nullable = false)
    private Long methodOptionId;

    @Column(name = "motive_option_id", nullable = false)
    private Long motiveOptionId;

    @Column(name = "evidence_option_id", nullable = false)
    private Long evidenceOptionId;

    @Column(name = "is_correct", nullable = false)
    private boolean isCorrect;

    @Column(name = "used_hint_count", nullable = false)
    private int usedHintCount;

    @Column(name = "wrong_attempt_count", nullable = false)
    private int wrongAttemptCount;

    @Column(name = "elapsed_seconds", nullable = false)
    private int elapsedSeconds;

    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt;

    @Column(name = "is_ranked", nullable = false)
    private boolean isRanked;

    protected Submission() {
    }

    public Submission(
        CaseFile caseFile,
        String playerToken,
        String nickname,
        Long culpritOptionId,
        Long methodOptionId,
        Long motiveOptionId,
        Long evidenceOptionId,
        boolean isCorrect,
        int usedHintCount,
        int wrongAttemptCount,
        int elapsedSeconds,
        boolean isRanked
    ) {
        this.caseFile = caseFile;
        this.playerToken = playerToken;
        this.nickname = nickname;
        this.culpritOptionId = culpritOptionId;
        this.methodOptionId = methodOptionId;
        this.motiveOptionId = motiveOptionId;
        this.evidenceOptionId = evidenceOptionId;
        this.isCorrect = isCorrect;
        this.usedHintCount = usedHintCount;
        this.wrongAttemptCount = wrongAttemptCount;
        this.elapsedSeconds = elapsedSeconds;
        this.isRanked = isRanked;
    }

    @PrePersist
    void onCreate() {
        if (submittedAt == null) {
            submittedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public CaseFile getCaseFile() {
        return caseFile;
    }

    public String getPlayerToken() {
        return playerToken;
    }

    public String getNickname() {
        return nickname;
    }

    public Long getCulpritOptionId() {
        return culpritOptionId;
    }

    public Long getMethodOptionId() {
        return methodOptionId;
    }

    public Long getMotiveOptionId() {
        return motiveOptionId;
    }

    public Long getEvidenceOptionId() {
        return evidenceOptionId;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public int getUsedHintCount() {
        return usedHintCount;
    }

    public int getWrongAttemptCount() {
        return wrongAttemptCount;
    }

    public int getElapsedSeconds() {
        return elapsedSeconds;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public boolean isRanked() {
        return isRanked;
    }
}
