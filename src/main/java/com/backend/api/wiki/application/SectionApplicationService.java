package com.backend.api.wiki.application;

import com.backend.api.security.error.ForbiddenException;
import com.backend.api.wiki.domain.exception.NotAllowedException;
import com.backend.api.wiki.domain.exception.NotFoundException;
import com.backend.api.wiki.api.dto.RevisionCreationDto;
import com.backend.api.wiki.api.dto.SectionDto;
import com.backend.api.wiki.api.dto.SectionPaginationDto;

import java.util.List;

/**
 * Application service for section manipulation
 */
public interface SectionApplicationService {
    List<SectionDto> getPublicSection(String id, SectionPaginationDto page) throws NotFoundException, ForbiddenException;
    List<SectionDto> getSection(String sectionId, String userId, SectionPaginationDto pagination) throws NotFoundException, ForbiddenException;
    SectionDto createSubSection(String id, RevisionCreationDto revisionContent, String userId) throws NotFoundException, ForbiddenException;
    SectionDto createRevision(String id, RevisionCreationDto revisionContent, String userId) throws NotFoundException, ForbiddenException;
    void deleteSection(String id, String userId) throws NotFoundException, NotAllowedException, ForbiddenException;
}
