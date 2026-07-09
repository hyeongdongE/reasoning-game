package com.mysterygame.casefile.repository;

import com.mysterygame.casefile.entity.CaseFile;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CaseFileRepository extends JpaRepository<CaseFile, Long> {
    Optional<CaseFile> findBySlug(String slug);
}
