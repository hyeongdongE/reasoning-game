package com.mysterygame.player.service;

import com.mysterygame.casefile.entity.CaseFile;
import com.mysterygame.casefile.repository.CaseFileRepository;
import com.mysterygame.common.exception.BadRequestException;
import com.mysterygame.common.exception.NotFoundException;
import com.mysterygame.player.dto.StartCaseRequest;
import com.mysterygame.player.dto.StartCaseResponse;
import com.mysterygame.player.entity.PlayerSession;
import com.mysterygame.player.repository.PlayerSessionRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlayerSessionService {
    private final CaseFileRepository caseFileRepository;
    private final PlayerSessionRepository playerSessionRepository;

    public PlayerSessionService(
        CaseFileRepository caseFileRepository,
        PlayerSessionRepository playerSessionRepository
    ) {
        this.caseFileRepository = caseFileRepository;
        this.playerSessionRepository = playerSessionRepository;
    }

    @Transactional
    public StartCaseResponse start(String slug, StartCaseRequest request) {
        String playerToken = cleanToken(request.playerToken());
        String nickname = cleanNickname(request.nickname());
        CaseFile caseFile = caseFileRepository.findBySlug(slug)
            .orElseThrow(() -> new NotFoundException("사건을 찾을 수 없습니다."));

        PlayerSession session = playerSessionRepository
            .findByCaseFileSlugAndPlayerToken(slug, playerToken)
            .map(existing -> {
                existing.updateNickname(nickname);
                return existing;
            })
            .orElseGet(() -> playerSessionRepository.save(new PlayerSession(
                caseFile,
                playerToken,
                nickname,
                LocalDateTime.now()
            )));

        return new StartCaseResponse(
            slug,
            session.getPlayerToken(),
            session.getNickname(),
            session.getStartedAt(),
            session.getUsedQuestionCount(),
            session.getQuestionLimit()
        );
    }

    private String cleanToken(String value) {
        String token = value == null ? "" : value.trim();
        if (token.isBlank()) {
            throw new BadRequestException("playerToken은 필수입니다.");
        }
        return token;
    }

    private String cleanNickname(String value) {
        String nickname = value == null ? "" : value.trim().replaceAll("\\s+", " ");
        if (nickname.length() < 2 || nickname.length() > 12) {
            throw new BadRequestException("닉네임은 2자 이상 12자 이하로 입력해 주세요.");
        }
        return nickname;
    }
}
