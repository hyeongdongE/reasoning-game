package com.mysterygame.player.entity;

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
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "player_sessions",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_player_session_case_token",
        columnNames = {"case_file_id", "player_token"}
    ),
    indexes = @Index(
        name = "idx_player_session_case_token",
        columnList = "case_file_id,player_token"
    )
)
public class PlayerSession {
    public static final int DEFAULT_QUESTION_LIMIT = 10;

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

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "question_limit", nullable = false, columnDefinition = "int default 10")
    private Integer questionLimit;

    @Column(name = "used_question_count", nullable = false, columnDefinition = "int default 0")
    private Integer usedQuestionCount;

    @Column(name = "hint_used_count", nullable = false, columnDefinition = "int default 0")
    private Integer hintUsedCount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected PlayerSession() {
    }

    public PlayerSession(
        CaseFile caseFile,
        String playerToken,
        String nickname,
        LocalDateTime startedAt
    ) {
        this.caseFile = caseFile;
        this.playerToken = playerToken;
        this.nickname = nickname;
        this.startedAt = startedAt;
        this.questionLimit = DEFAULT_QUESTION_LIMIT;
        this.usedQuestionCount = 0;
        this.hintUsedCount = 0;
    }

    public void updateNickname(String nickname) {
        this.nickname = nickname;
    }

    public void incrementUsedQuestionCount() {
        this.usedQuestionCount = getUsedQuestionCount() + 1;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (questionLimit == null) {
            questionLimit = DEFAULT_QUESTION_LIMIT;
        }
        if (usedQuestionCount == null) {
            usedQuestionCount = 0;
        }
        if (hintUsedCount == null) {
            hintUsedCount = 0;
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

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public Integer getQuestionLimit() {
        return questionLimit;
    }

    public Integer getUsedQuestionCount() {
        return usedQuestionCount == null ? 0 : usedQuestionCount;
    }

    public Integer getHintUsedCount() {
        return hintUsedCount == null ? 0 : hintUsedCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
