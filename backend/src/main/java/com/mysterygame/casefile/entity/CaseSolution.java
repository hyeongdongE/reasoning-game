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

    @Column(name = "culprit_name", nullable = false, length = 100)
    private String culpritName;

    @Lob
    @Column(name = "motive_canonical", nullable = false, columnDefinition = "TEXT")
    private String motiveCanonical;

    @Lob
    @Column(name = "motive_keyword_groups_json", nullable = false, columnDefinition = "TEXT")
    private String motiveKeywordGroupsJson;

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String explanation;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected CaseSolution() {
    }

    public CaseSolution(
        CaseFile caseFile,
        String culpritName,
        String motiveCanonical,
        String motiveKeywordGroupsJson,
        String explanation
    ) {
        this.caseFile = caseFile;
        this.culpritName = culpritName;
        this.motiveCanonical = motiveCanonical;
        this.motiveKeywordGroupsJson = motiveKeywordGroupsJson;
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

    public String getCulpritName() {
        return culpritName;
    }

    public String getMotiveCanonical() {
        return motiveCanonical;
    }

    public String getMotiveKeywordGroupsJson() {
        return motiveKeywordGroupsJson;
    }

    public String getExplanation() {
        return explanation;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
