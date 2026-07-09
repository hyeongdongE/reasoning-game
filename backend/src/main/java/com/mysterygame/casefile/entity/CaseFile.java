package com.mysterygame.casefile.entity;

import com.mysterygame.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "case_files",
    indexes = @Index(name = "idx_case_file_slug", columnList = "slug")
)
public class CaseFile extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(nullable = false, length = 200)
    private String title;

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String summary;

    @Column(nullable = false, length = 50)
    private String difficulty;

    @Column(name = "suspect_count", nullable = false)
    private int suspectCount;

    @Column(name = "clue_count", nullable = false)
    private int clueCount;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "opened_at", nullable = false)
    private LocalDateTime openedAt;

    @Column(name = "revealed_at")
    private LocalDateTime revealedAt;

    protected CaseFile() {
    }

    public CaseFile(
        String slug,
        String title,
        String summary,
        String difficulty,
        int suspectCount,
        int clueCount,
        String status,
        LocalDateTime openedAt
    ) {
        this.slug = slug;
        this.title = title;
        this.summary = summary;
        this.difficulty = difficulty;
        this.suspectCount = suspectCount;
        this.clueCount = clueCount;
        this.status = status;
        this.openedAt = openedAt;
    }

    public Long getId() {
        return id;
    }

    public String getSlug() {
        return slug;
    }

    public String getTitle() {
        return title;
    }

    public String getSummary() {
        return summary;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public int getSuspectCount() {
        return suspectCount;
    }

    public int getClueCount() {
        return clueCount;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getOpenedAt() {
        return openedAt;
    }

    public LocalDateTime getRevealedAt() {
        return revealedAt;
    }
}
