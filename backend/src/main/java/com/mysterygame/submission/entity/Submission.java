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
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "submissions",
    indexes = @Index(
        name = "idx_submission_ranking",
        columnList = "case_file_id,is_correct,is_ranked,elapsed_seconds,used_question_count,used_hint_count,wrong_attempt_count,submitted_at"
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

    @Lob
    @Column(name = "culprit_text", nullable = false, columnDefinition = "TEXT")
    private String culpritText;

    @Lob
    @Column(name = "motive_text", nullable = false, columnDefinition = "TEXT")
    private String motiveText;

    @Column(name = "culprit_correct", nullable = false)
    private boolean culpritCorrect;

    @Column(name = "motive_correct", nullable = false)
    private boolean motiveCorrect;

    @Column(name = "is_correct", nullable = false)
    private boolean isCorrect;

    @Column(name = "used_hint_count", nullable = false, columnDefinition = "int default 0")
    private int usedHintCount;

    @Column(name = "used_question_count", nullable = false, columnDefinition = "int default 0")
    private Integer usedQuestionCount;

    @Column(name = "wrong_attempt_count", nullable = false, columnDefinition = "int default 0")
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
        String culpritText,
        String motiveText,
        boolean culpritCorrect,
        boolean motiveCorrect,
        boolean isCorrect,
        int usedHintCount,
        int usedQuestionCount,
        int wrongAttemptCount,
        int elapsedSeconds,
        boolean isRanked
    ) {
        this.caseFile = caseFile;
        this.playerToken = playerToken;
        this.nickname = nickname;
        this.culpritText = culpritText;
        this.motiveText = motiveText;
        this.culpritCorrect = culpritCorrect;
        this.motiveCorrect = motiveCorrect;
        this.isCorrect = isCorrect;
        this.usedHintCount = usedHintCount;
        this.usedQuestionCount = usedQuestionCount;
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

    public String getCulpritText() {
        return culpritText;
    }

    public String getMotiveText() {
        return motiveText;
    }

    public boolean isCulpritCorrect() {
        return culpritCorrect;
    }

    public boolean isMotiveCorrect() {
        return motiveCorrect;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public int getUsedHintCount() {
        return usedHintCount;
    }

    public int getUsedQuestionCount() {
        return usedQuestionCount == null ? 0 : usedQuestionCount;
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
