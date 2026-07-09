package com.mysterygame.player.repository;

import com.mysterygame.player.entity.PlayerSession;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerSessionRepository extends JpaRepository<PlayerSession, Long> {
    Optional<PlayerSession> findByCaseFileSlugAndPlayerToken(String slug, String playerToken);

    void deleteByCaseFileSlug(String slug);
}
