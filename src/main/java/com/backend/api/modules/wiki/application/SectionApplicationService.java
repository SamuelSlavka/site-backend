package com.backend.api.modules.wiki.application;

import com.backend.api.security.error.ForbiddenException;
import com.backend.api.wiki.error.NotAllowedException;
import com.backend.api.wiki.error.NotFoundException;
import com.backend.api.wiki.model.RevisionCreationDto;
import com.backend.api.wiki.model.SectionDto;
import com.backend.api.wiki.model.SectionPaginationDto;
import com.backend.api.wiki.service.SectionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SectionApplicationService {
    private final SectionService sectionService;

    public SectionApplicationService(SectionService sectionService) {
        this.sectionService = sectionService;
    }

    public List<SectionDto> getPublicSection(String sectionId, SectionPaginationDto page)
            throws NotFoundException, ForbiddenException {
        return sectionService.getPublicSection(sectionId, page);
    }

    public List<SectionDto> getSection(String sectionId, String userId, SectionPaginationDto page)
            throws NotFoundException, ForbiddenException {
        return sectionService.getSection(sectionId, userId, page);
    }

    public SectionDto createSubSection(String sectionId, RevisionCreationDto request, String userId)
            throws NotFoundException, ForbiddenException {
        return sectionService.createSubSection(sectionId, request, userId);
    }

    public SectionDto createRevision(String sectionId, RevisionCreationDto request, String userId)
            throws NotFoundException, ForbiddenException {
        return sectionService.createRevision(sectionId, request, userId);
    }

    public void deleteSection(String sectionId, String userId)
            throws NotFoundException, NotAllowedException, ForbiddenException {
        sectionService.deleteSection(sectionId, userId);
    }
}
