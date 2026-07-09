package com.mysterygame.casefile.service;

import com.mysterygame.casefile.dto.AnswerOptionResponse;
import com.mysterygame.casefile.dto.CaseDetailResponse;
import com.mysterygame.casefile.dto.CaseFileResponse;
import com.mysterygame.casefile.dto.CaseImageResponse;
import com.mysterygame.casefile.dto.CaseListItemResponse;
import com.mysterygame.casefile.dto.ClueResponse;
import com.mysterygame.casefile.dto.SuspectResponse;
import com.mysterygame.casefile.entity.AnswerOption;
import com.mysterygame.casefile.entity.CaseFile;
import com.mysterygame.casefile.entity.CaseImage;
import com.mysterygame.casefile.entity.Clue;
import com.mysterygame.casefile.entity.Suspect;
import com.mysterygame.casefile.repository.AnswerOptionRepository;
import com.mysterygame.casefile.repository.CaseFileRepository;
import com.mysterygame.casefile.repository.CaseImageRepository;
import com.mysterygame.casefile.repository.ClueRepository;
import com.mysterygame.casefile.repository.SuspectRepository;
import com.mysterygame.common.exception.NotFoundException;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CaseFileService {
    private final CaseFileRepository caseFileRepository;
    private final CaseImageRepository caseImageRepository;
    private final SuspectRepository suspectRepository;
    private final ClueRepository clueRepository;
    private final AnswerOptionRepository answerOptionRepository;

    public CaseFileService(
        CaseFileRepository caseFileRepository,
        CaseImageRepository caseImageRepository,
        SuspectRepository suspectRepository,
        ClueRepository clueRepository,
        AnswerOptionRepository answerOptionRepository
    ) {
        this.caseFileRepository = caseFileRepository;
        this.caseImageRepository = caseImageRepository;
        this.suspectRepository = suspectRepository;
        this.clueRepository = clueRepository;
        this.answerOptionRepository = answerOptionRepository;
    }

    @Transactional(readOnly = true)
    public List<CaseListItemResponse> getCases() {
        return caseFileRepository.findAll(Sort.by(Sort.Direction.DESC, "openedAt")).stream()
            .map(caseFile -> new CaseListItemResponse(
                caseFile.getSlug(),
                caseFile.getTitle(),
                caseFile.getSummary(),
                caseFile.getDifficulty(),
                caseFile.getSuspectCount(),
                caseFile.getClueCount(),
                caseFile.getStatus(),
                getThumbnailImageUrl(caseFile.getSlug())
            ))
            .toList();
    }

    @Transactional(readOnly = true)
    public CaseDetailResponse getCaseDetail(String slug) {
        CaseFile caseFile = getCaseFileOrThrow(slug);
        List<CaseImage> images = caseImageRepository.findByCaseFileSlugOrderBySortOrderAsc(slug);
        List<Suspect> suspects = suspectRepository.findByCaseFileSlugOrderBySortOrderAsc(slug);
        List<Clue> clues = clueRepository.findByCaseFileSlugOrderBySortOrderAsc(slug);
        List<AnswerOption> options =
            answerOptionRepository.findByCaseFileSlugOrderByCategoryAscSortOrderAsc(slug);

        return new CaseDetailResponse(
            toCaseFileResponse(caseFile),
            images.stream().map(this::toImageResponse).toList(),
            suspects.stream().map(this::toSuspectResponse).toList(),
            clues.stream().map(this::toClueResponse).toList(),
            toGroupedAnswerOptions(options)
        );
    }

    @Transactional(readOnly = true)
    public CaseFile getCaseFileOrThrow(String slug) {
        return caseFileRepository.findBySlug(slug)
            .orElseThrow(() -> new NotFoundException("사건을 찾을 수 없습니다."));
    }

    private String getThumbnailImageUrl(String slug) {
        return caseImageRepository.findByCaseFileSlugOrderBySortOrderAsc(slug).stream()
            .min(Comparator.comparingInt(CaseImage::getSortOrder))
            .map(CaseImage::getImageUrl)
            .orElse(null);
    }

    private CaseFileResponse toCaseFileResponse(CaseFile caseFile) {
        return new CaseFileResponse(
            caseFile.getId(),
            caseFile.getSlug(),
            caseFile.getTitle(),
            caseFile.getSummary(),
            caseFile.getDifficulty(),
            caseFile.getSuspectCount(),
            caseFile.getClueCount(),
            caseFile.getStatus(),
            caseFile.getOpenedAt(),
            caseFile.getRevealedAt(),
            caseFile.getCreatedAt(),
            caseFile.getUpdatedAt()
        );
    }

    private CaseImageResponse toImageResponse(CaseImage image) {
        return new CaseImageResponse(
            image.getId(),
            image.getImageUrl(),
            image.getTitle(),
            image.getSortOrder()
        );
    }

    private SuspectResponse toSuspectResponse(Suspect suspect) {
        return new SuspectResponse(
            suspect.getId(),
            suspect.getName(),
            suspect.getRole(),
            suspect.getDescription(),
            suspect.getFirstStatement(),
            suspect.getSuspiciousPoint(),
            suspect.getSortOrder()
        );
    }

    private ClueResponse toClueResponse(Clue clue) {
        return new ClueResponse(
            clue.getId(),
            clue.getTitle(),
            clue.getDescription(),
            clue.getSortOrder()
        );
    }

    private Map<String, List<AnswerOptionResponse>> toGroupedAnswerOptions(
        List<AnswerOption> options
    ) {
        return options.stream()
            .collect(Collectors.groupingBy(
                AnswerOption::getCategory,
                LinkedHashMap::new,
                Collectors.mapping(this::toAnswerOptionResponse, Collectors.toList())
            ));
    }

    private AnswerOptionResponse toAnswerOptionResponse(AnswerOption option) {
        return new AnswerOptionResponse(
            option.getId(),
            option.getCategory(),
            option.getLabel(),
            option.getValue(),
            option.getSortOrder()
        );
    }
}
