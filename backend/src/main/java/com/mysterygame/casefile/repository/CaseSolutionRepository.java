package com.mysterygame.casefile.repository;

import com.mysterygame.casefile.entity.CaseSolution;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CaseSolutionRepository extends JpaRepository<CaseSolution, Long> {
    Optional<CaseSolution> findByCaseFileSlug(String slug);

    void deleteByCaseFileSlug(String slug);
}
