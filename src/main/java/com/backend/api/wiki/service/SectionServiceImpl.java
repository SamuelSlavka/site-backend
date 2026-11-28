package com.backend.api.wiki.service;

import com.backend.api.core.error.ForbiddenException;
import com.backend.api.core.error.NotAllowedException;
import com.backend.api.core.error.NotFoundException;
import com.backend.api.wiki.entity.Revision;
import com.backend.api.wiki.entity.Section;
import com.backend.api.wiki.model.RevisionCreationDto;
import com.backend.api.wiki.model.SectionDto;
import com.backend.api.wiki.model.SectionPaginationDto;
import com.backend.api.wiki.projection.SectionProjection;
import com.backend.api.wiki.repository.ArticleRepository;
import com.backend.api.wiki.repository.SectionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
public class SectionServiceImpl implements SectionService {
    private static final Logger logger = LoggerFactory.getLogger(SectionServiceImpl.class);

    private final ArticleRepository articleRepository;
    private final SectionRepository sectionRepository;
    private final WikiPermissions permissions;

    public SectionServiceImpl(ArticleRepository articleRepository, SectionRepository sectionRepository,
                              WikiPermissions permissions) {
        this.articleRepository = articleRepository;
        this.sectionRepository = sectionRepository;
        this.permissions = permissions;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SectionDto> getPublicSection(String sectionId, SectionPaginationDto page) {
        return getReadableSectionList(sectionId, null, page);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SectionDto> getSection(String sectionId, String userId, SectionPaginationDto page) {
        return getReadableSectionList(sectionId, userId, page);
    }

    @Override
    @Transactional
    public SectionDto createSubSection(String id, RevisionCreationDto revisionContent, String userId) {
        Section superSection = findSection(id);
        if (!permissions.canAddSubsection(superSection, userId)) {
            throw new ForbiddenException("You cant add a section here");
        }
        if (superSection.getDepth() >= Section.MAX_DEPTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Maximum section depth reached");
        }
        Section newSection = new Section(new Revision(revisionContent, userId), superSection, userId);
        superSection.getSubsections().add(newSection);
        sectionRepository.save(newSection);
        sectionRepository.flush();
        logger.info("User {} created subsection {}", userId, newSection.getId());
        return new SectionDto(newSection);
    }

    @Override
    @Transactional
    public SectionDto createRevision(String id, RevisionCreationDto revisionContent, String userId) {
        Section section = findSection(id);
        if (!permissions.canModify(section, userId)) {
            throw new ForbiddenException("You cant edit this section");
        }
        Revision revision = new Revision(revisionContent, userId);
        section.getRevisions().add(revision);
        section.setLatestRevision(revision);
        sectionRepository.flush();
        logger.info("User {} updated revision {}", userId, revision.getId());
        return new SectionDto(section);
    }

    @Override
    @Transactional
    public void deleteSection(String id, String userId) {
        Section section = findSection(id);
        if (!permissions.canModify(section, userId)) {
            throw new ForbiddenException("You cant delete this section");
        }
        if (section.getDepth() == 0) {
            throw new NotAllowedException("Cant delete top section");
        }
        section.delete();
        sectionRepository.save(section);
        logger.info("User {} deleted section {}", userId, section.getId());
    }

    public SectionDto sectionProjectionToDto(SectionProjection proj) {
        return new SectionDto(proj.getId(), proj.getLatestRevision(), proj.getSuperSection(), proj.getSectionOrder(),
                proj.getDepth(), proj.getCreatedBy(), proj.getArticle(), proj.getText(), proj.getTitle());
    }

    private Section findSection(String id) {
        return sectionRepository.findByIdAndDeletedFalse(id).orElseThrow(() -> new NotFoundException("Section not found"));
    }

    /**
     * @param userId null for anonymous requests
     */
    private List<SectionDto> getReadableSectionList(String sectionId, String userId, SectionPaginationDto page) {
        List<SectionDto> sections = getSectionList(sectionId, page);
        String articleId = sections.getFirst().getArticle();
        if (Objects.isNull(articleId) || !permissions.canRead(articleRepository.getReferenceById(articleId), userId)) {
            throw new ForbiddenException("You cant view this section");
        }
        logger.info("User {} got section {} and {} subsections", userId, sectionId, sections.size());
        return sections;
    }

    private List<SectionDto> getSectionList(String sectionId, SectionPaginationDto page) {
        int start = page.getPage() * page.getPageSize();
        int end = start + page.getPageSize();
        List<SectionProjection> sectionProjectionList = sectionRepository.findRecursiveById(sectionId,
                page.getLimit(), page.getInitDepth(), start, end);
        if (sectionProjectionList.isEmpty()) {
            throw new NotFoundException("Section not found");
        }
        return sectionProjectionList.stream().map(this::sectionProjectionToDto).toList();
    }
}
