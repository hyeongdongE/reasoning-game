package com.mysterygame.investigation.entity;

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
    name = "investigation_question_examples",
    indexes = @Index(
        name = "idx_investigation_question_example_item",
        columnList = "investigation_item_id"
    )
)
public class InvestigationQuestionExample {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "investigation_item_id", nullable = false)
    private InvestigationItem investigationItem;

    @Lob
    @Column(name = "example_question", nullable = false, columnDefinition = "TEXT")
    private String exampleQuestion;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected InvestigationQuestionExample() {
    }

    public InvestigationQuestionExample(
        InvestigationItem investigationItem,
        String exampleQuestion
    ) {
        this.investigationItem = investigationItem;
        this.exampleQuestion = exampleQuestion;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public InvestigationItem getInvestigationItem() {
        return investigationItem;
    }

    public String getExampleQuestion() {
        return exampleQuestion;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
