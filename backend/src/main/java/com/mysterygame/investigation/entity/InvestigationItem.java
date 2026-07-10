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
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "investigation_items",
    indexes = {
        @Index(name = "idx_investigation_item_case", columnList = "case_file_id"),
        @Index(name = "idx_investigation_item_category", columnList = "category"),
        @Index(name = "idx_investigation_item_case_category", columnList = "case_file_id,category")
    }
)
public class InvestigationItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_file_id", nullable = false)
    private CaseFile caseFile;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(nullable = false, length = 100)
    private String target;

    @Column(nullable = false, length = 150)
    private String title;

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String answer;

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String keywords;

    @Column(nullable = false, length = 20)
    private String importance;

    @Column(name = "spoiler_level", nullable = false)
    private Integer spoilerLevel;

    @Column(name = "judgement_risk", nullable = false, length = 20)
    private String judgementRisk;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected InvestigationItem() {
    }

    public InvestigationItem(
        CaseFile caseFile,
        String category,
        String target,
        String title,
        String answer,
        String keywords,
        String importance,
        Integer spoilerLevel,
        String judgementRisk,
        Integer sortOrder
    ) {
        this.caseFile = caseFile;
        this.category = category;
        this.target = target;
        this.title = title;
        this.answer = answer;
        this.keywords = keywords;
        this.importance = importance;
        this.spoilerLevel = spoilerLevel;
        this.judgementRisk = judgementRisk;
        this.sortOrder = sortOrder;
    }

    public InvestigationItem(
        CaseFile caseFile,
        String category,
        String title,
        String answer,
        String keywords,
        Integer sortOrder
    ) {
        this(
            caseFile,
            category,
            title,
            title,
            answer,
            keywords,
            "MEDIUM",
            1,
            "LOW",
            sortOrder
        );
    }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public CaseFile getCaseFile() {
        return caseFile;
    }

    public String getCategory() {
        return category;
    }

    public String getTarget() {
        return target;
    }

    public String getTitle() {
        return title;
    }

    public String getAnswer() {
        return answer;
    }

    public String getKeywords() {
        return keywords;
    }

    public String getImportance() {
        return importance;
    }

    public Integer getSpoilerLevel() {
        return spoilerLevel;
    }

    public String getJudgementRisk() {
        return judgementRisk;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
