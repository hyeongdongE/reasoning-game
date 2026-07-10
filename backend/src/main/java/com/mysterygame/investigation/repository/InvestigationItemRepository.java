package com.mysterygame.investigation.repository;

import com.mysterygame.investigation.entity.InvestigationItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvestigationItemRepository extends JpaRepository<InvestigationItem, Long> {
    List<InvestigationItem> findByCaseFileSlugOrderBySortOrderAsc(String slug);

    void deleteByCaseFileSlug(String slug);
}
