package com.mysterygame.investigation.repository;

import com.mysterygame.investigation.entity.PlayerQuestion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerQuestionRepository extends JpaRepository<PlayerQuestion, Long> {
    List<PlayerQuestion> findByCaseFileSlugAndPlayerTokenOrderByAskedAtAsc(
        String slug,
        String playerToken
    );

    void deleteByCaseFileSlug(String slug);
}
