package com.mysterygame.casefile.repository;

import com.mysterygame.casefile.entity.Suspect;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SuspectRepository extends JpaRepository<Suspect, Long> {
    List<Suspect> findByCaseFileSlugOrderBySortOrderAsc(String slug);

    void deleteByCaseFileSlug(String slug);
}
