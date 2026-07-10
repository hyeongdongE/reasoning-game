package com.mysterygame.casefile.repository;

import com.mysterygame.casefile.entity.AnswerOption;
import com.mysterygame.casefile.entity.CaseFile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnswerOptionRepository extends JpaRepository<AnswerOption, Long> {
    List<AnswerOption> findByCaseFileSlugOrderByCategoryAscSortOrderAsc(String slug);

    List<AnswerOption> findByCaseFileAndCategoryOrderBySortOrderAsc(
        CaseFile caseFile,
        String category
    );

    Optional<AnswerOption> findByCaseFileAndCategoryAndValue(
        CaseFile caseFile,
        String category,
        String value
    );

    Optional<AnswerOption> findByIdAndCaseFileAndCategory(
        Long id,
        CaseFile caseFile,
        String category
    );

    void deleteByCaseFileSlug(String slug);
}
