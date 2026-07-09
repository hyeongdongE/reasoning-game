package com.mysterygame.casefile.repository;

import com.mysterygame.casefile.entity.CaseImage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CaseImageRepository extends JpaRepository<CaseImage, Long> {
    List<CaseImage> findByCaseFileSlugOrderBySortOrderAsc(String slug);

    void deleteByCaseFileSlug(String slug);
}
