package com.mysterygame.casefile.repository;

import com.mysterygame.casefile.entity.Clue;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClueRepository extends JpaRepository<Clue, Long> {
    List<Clue> findByCaseFileSlugOrderBySortOrderAsc(String slug);

    void deleteByCaseFileSlug(String slug);
}
