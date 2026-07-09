package com.mysterygame.casefile.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "suspects")
public class Suspect {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_file_id", nullable = false)
    private CaseFile caseFile;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100)
    private String role;

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Lob
    @Column(name = "first_statement", nullable = false, columnDefinition = "TEXT")
    private String firstStatement;

    @Lob
    @Column(name = "suspicious_point", nullable = false, columnDefinition = "TEXT")
    private String suspiciousPoint;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected Suspect() {
    }

    public Suspect(
        CaseFile caseFile,
        String name,
        String role,
        String description,
        String firstStatement,
        String suspiciousPoint,
        int sortOrder
    ) {
        this.caseFile = caseFile;
        this.name = name;
        this.role = role;
        this.description = description;
        this.firstStatement = firstStatement;
        this.suspiciousPoint = suspiciousPoint;
        this.sortOrder = sortOrder;
    }

    public Long getId() {
        return id;
    }

    public CaseFile getCaseFile() {
        return caseFile;
    }

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }

    public String getDescription() {
        return description;
    }

    public String getFirstStatement() {
        return firstStatement;
    }

    public String getSuspiciousPoint() {
        return suspiciousPoint;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}
