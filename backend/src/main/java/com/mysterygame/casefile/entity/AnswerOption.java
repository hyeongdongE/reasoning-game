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
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "answer_options",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_answer_option_case_category_value",
        columnNames = {"case_file_id", "category", "value"}
    )
)
public class AnswerOption {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_file_id", nullable = false)
    private CaseFile caseFile;

    @Column(nullable = false, length = 30)
    private String category;

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String label;

    @Column(nullable = false, length = 100)
    private String value;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected AnswerOption() {
    }

    public AnswerOption(
        CaseFile caseFile,
        String category,
        String label,
        String value,
        int sortOrder
    ) {
        this.caseFile = caseFile;
        this.category = category;
        this.label = label;
        this.value = value;
        this.sortOrder = sortOrder;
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

    public String getLabel() {
        return label;
    }

    public String getValue() {
        return value;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}
