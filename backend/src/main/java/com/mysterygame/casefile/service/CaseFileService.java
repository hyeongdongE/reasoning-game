package com.mysterygame.casefile.service;

import com.mysterygame.casefile.dto.CaseDetailResponse;
import com.mysterygame.casefile.dto.CaseFileResponse;
import com.mysterygame.casefile.dto.CaseImageResponse;
import com.mysterygame.casefile.dto.CaseListItemResponse;
import com.mysterygame.casefile.dto.SuspectResponse;
import com.mysterygame.casefile.entity.CaseFile;
import com.mysterygame.casefile.entity.CaseImage;
import com.mysterygame.casefile.entity.Suspect;
import com.mysterygame.casefile.repository.CaseFileRepository;
import com.mysterygame.casefile.repository.CaseImageRepository;
import com.mysterygame.casefile.repository.SuspectRepository;
import com.mysterygame.common.exception.NotFoundException;
import java.util.Comparator;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CaseFileService {
    private final CaseFileRepository caseFileRepository;
    private final CaseImageRepository caseImageRepository;
    private final SuspectRepository suspectRepository;

    public CaseFileService(
        CaseFileRepository caseFileRepository,
        CaseImageRepository caseImageRepository,
        SuspectRepository suspectRepository
    ) {
        this.caseFileRepository = caseFileRepository;
        this.caseImageRepository = caseImageRepository;
        this.suspectRepository = suspectRepository;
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
        List<CaseImage> images = caseImageRepository.findByCaseFileSlugOrderBySortOrderAsc(slug).stream()
            .filter(image -> image.getSortOrder() <= 3)
            .toList();
        List<Suspect> suspects = suspectRepository.findByCaseFileSlugOrderBySortOrderAsc(slug);

        return new CaseDetailResponse(
            toCaseFileResponse(caseFile),
            images.stream().map(this::toImageResponse).toList(),
            suspects.stream().map(this::toSuspectResponse).toList()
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
            suspect.getSortOrder()
        );
    }
}
