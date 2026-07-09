package com.mysterygame.casefile.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "case_solutions")
public class CaseSolution {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_file_id", nullable = false, unique = true)
    private CaseFile caseFile;

    @Column(name = "culprit_option_id", nullable = false)
    private Long culpritOptionId;

    @Column(name = "method_option_id", nullable = false)
    private Long methodOptionId;

    @Column(name = "motive_option_id", nullable = false)
    private Long motiveOptionId;

    @Column(name = "evidence_option_id", nullable = false)
    private Long evidenceOptionId;

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String explanation;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected CaseSolution() {
    }

    public CaseSolution(
        CaseFile caseFile,
        Long culpritOptionId,
        Long methodOptionId,
        Long motiveOptionId,
        Long evidenceOptionId,
        String explanation
    ) {
        this.caseFile = caseFile;
        this.culpritOptionId = culpritOptionId;
        this.methodOptionId = methodOptionId;
        this.motiveOptionId = motiveOptionId;
        this.evidenceOptionId = evidenceOptionId;
        this.explanation = explanation;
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

    public CaseFile getCaseFile() {
        return caseFile;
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

    public String getExplanation() {
        return explanation;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
