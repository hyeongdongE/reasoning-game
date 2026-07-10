package com.mysterygame.investigation.entity;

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
    name = "player_questions",
    indexes = @Index(
        name = "idx_player_question_case_token",
        columnList = "case_file_id,player_token"
    )
)
public class PlayerQuestion {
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
    @Column(nullable = false, columnDefinition = "TEXT")
    private String question;

    @Column(name = "question_type", nullable = false, length = 50)
    private String questionType;

    @Lob
    @Column(name = "matched_item_ids", nullable = false, columnDefinition = "TEXT")
    private String matchedItemIds;

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String answer;

    @Column(name = "consumed_question", nullable = false)
    private boolean consumedQuestion;

    @Column(name = "asked_at", nullable = false, updatable = false)
    private LocalDateTime askedAt;

    protected PlayerQuestion() {
    }

    public PlayerQuestion(
        CaseFile caseFile,
        String playerToken,
        String nickname,
        String question,
        String questionType,
        String matchedItemIds,
        String answer,
        boolean consumedQuestion
    ) {
        this.caseFile = caseFile;
        this.playerToken = playerToken;
        this.nickname = nickname;
        this.question = question;
        this.questionType = questionType;
        this.matchedItemIds = matchedItemIds;
        this.answer = answer;
        this.consumedQuestion = consumedQuestion;
    }

    @PrePersist
    void onCreate() {
        if (askedAt == null) {
            askedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }
}
