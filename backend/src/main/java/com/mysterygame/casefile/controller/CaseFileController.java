package com.mysterygame.casefile.controller;

import com.mysterygame.casefile.dto.CaseDetailResponse;
import com.mysterygame.casefile.dto.CaseListItemResponse;
import com.mysterygame.casefile.service.CaseFileService;
import com.mysterygame.investigation.dto.AskQuestionResponse;
import com.mysterygame.investigation.dto.InvestigationAnswerResponse;
import com.mysterygame.investigation.dto.InvestigationQuestionRequest;
import com.mysterygame.investigation.service.InvestigationService;
import com.mysterygame.player.dto.StartCaseRequest;
import com.mysterygame.player.dto.StartCaseResponse;
import com.mysterygame.player.service.PlayerSessionService;
import com.mysterygame.ranking.dto.RankingResponse;
import com.mysterygame.ranking.service.RankingService;
import com.mysterygame.submission.dto.SubmitRequest;
import com.mysterygame.submission.dto.SubmitResponse;
import com.mysterygame.submission.service.SubmissionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/cases")
public class CaseFileController {
    private final CaseFileService caseFileService;
    private final PlayerSessionService playerSessionService;
    private final InvestigationService investigationService;
    private final SubmissionService submissionService;
    private final RankingService rankingService;

    public CaseFileController(
        CaseFileService caseFileService,
        PlayerSessionService playerSessionService,
        InvestigationService investigationService,
        SubmissionService submissionService,
        RankingService rankingService
    ) {
        this.caseFileService = caseFileService;
        this.playerSessionService = playerSessionService;
        this.investigationService = investigationService;
        this.submissionService = submissionService;
        this.rankingService = rankingService;
    }

    @GetMapping
    public List<CaseListItemResponse> getCases() {
        return caseFileService.getCases();
    }

    @GetMapping("/{slug}")
    public CaseDetailResponse getCase(@PathVariable String slug) {
        return caseFileService.getCaseDetail(slug);
    }

    @PostMapping("/{slug}/start")
    public StartCaseResponse start(
        @PathVariable String slug,
        @Valid @RequestBody StartCaseRequest request
    ) {
        return playerSessionService.start(slug, request);
    }

    @PostMapping("/{slug}/investigation/questions")
    public InvestigationAnswerResponse askInvestigationQuestion(
        @PathVariable String slug,
        @Valid @RequestBody InvestigationQuestionRequest request
    ) {
        return investigationService.ask(slug, request);
    }

    @PostMapping("/{slug}/ask")
    public AskQuestionResponse ask(
        @PathVariable String slug,
        @Valid @RequestBody InvestigationQuestionRequest request
    ) {
        return investigationService.askQuestion(slug, request);
    }

    @PostMapping("/{slug}/submit")
    public SubmitResponse submit(
        @PathVariable String slug,
        @Valid @RequestBody SubmitRequest request
    ) {
        return submissionService.submit(slug, request);
    }

    @GetMapping("/{slug}/ranking")
    public RankingResponse getRanking(@PathVariable String slug) {
        return new RankingResponse(rankingService.getRanking(slug));
    }
}
