package com.mysterygame.investigation.repository;

import com.mysterygame.investigation.entity.InvestigationQuestionExample;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvestigationQuestionExampleRepository
    extends JpaRepository<InvestigationQuestionExample, Long> {
    List<InvestigationQuestionExample> findByInvestigationItemCaseFileSlug(String slug);

    void deleteByInvestigationItemCaseFileSlug(String slug);
}
