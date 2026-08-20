package com.backend.api.wiki.application;

import com.backend.api.core.security.RoleChecker;
import com.backend.api.modules.wiki.domain.WikiAccessPolicy;
import com.backend.api.security.error.ForbiddenException;
import com.backend.api.wiki.domain.Article;
import com.backend.api.wiki.domain.Revision;
import com.backend.api.wiki.domain.Section;
import com.backend.api.wiki.domain.exception.NotAllowedException;
import com.backend.api.wiki.domain.exception.NotFoundException;
import com.backend.api.wiki.api.dto.RevisionCreationDto;
import com.backend.api.wiki.api.dto.SectionDto;
import com.backend.api.wiki.api.dto.SectionPaginationDto;
import com.backend.api.wiki.infrastructure.SectionProjection;
import com.backend.api.wiki.infrastructure.ArticleRepository;
import com.backend.api.wiki.infrastructure.SectionRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Implementation of section application service
 */
@Service
public class SectionApplicationServiceImpl implements SectionApplicationService {
    private final Logger logger = LoggerFactory.getLogger(SectionApplicationServiceImpl.class);
    private final ArticleRepository articleRepository;
    private final SectionRepository sectionRepository;
    private final HttpServletRequest servletRequest;
    private final RoleChecker roleChecker;
    private final WikiAccessPolicy wikiAccessPolicy;

    public SectionApplicationServiceImpl(ArticleRepository articleRepository, SectionRepository sectionRepository,
                                        HttpServletRequest servletRequest, RoleChecker roleChecker,
                                        WikiAccessPolicy wikiAccessPolicy) {
        this.articleRepository = articleRepository;
        this.sectionRepository = sectionRepository;
        this.servletRequest = servletRequest;
        this.roleChecker = roleChecker;
        this.wikiAccessPolicy = wikiAccessPolicy;
    }

    @Override
    @Transactional
    public List<SectionDto> getPublicSection(String sectionId, SectionPaginationDto page) throws NotFoundException,
            ForbiddenException {
        List<SectionDto> sectionDtoList = getSectionList(sectionId, page);
        SectionDto head = sectionDtoList.get(0);

        if (Objects.isNull(head.getArticle()) || this.readPublicDisabled(head.getArticle())) {
            throw new ForbiddenException("Section " + sectionId + " is not public");
        }

        this.logger.info("Retrieved section {} with {} subsections", sectionId, sectionDtoList.size());
        return sectionDtoList;
    }

    @Override
    @Transactional
    public List<SectionDto> getSection(String sectionId, String userId, SectionPaginationDto page)
            throws NotFoundException, ForbiddenException {
        List<SectionDto> sectionList = this.getSectionList(sectionId, page);
        SectionDto head = sectionList.get(0);

        if (this.readAnyDisabled(head.getArticle(), userId)) {
            throw new ForbiddenException("User " + userId + " does not have permission to view section " + sectionId);
        }
        this.logger.info("Retrieved section {} for user {} with {} subsections", sectionId, userId, sectionList.size());
        return sectionList;
    }

    @Override
    @Transactional
    public SectionDto createSubSection(String id, RevisionCreationDto revisionContent, String userId)
            throws NotFoundException, ForbiddenException {
        Section superSection = sectionRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Section " + id + " not found"));
        Set<Section> subSections = superSection.getSubsections();

        if (this.createDisabled(superSection, userId)) {
            throw new ForbiddenException("User " + userId + " does not have permission to create subsection under " + id);
        }

        Revision revision = new Revision(revisionContent, userId);
        Section newSection = new Section(revision, superSection, userId);

        subSections.add(newSection);
        superSection.setSubsections(subSections);

        sectionRepository.save(newSection);
        sectionRepository.flush();
        this.logger.info("User {} created subsection {}", userId, newSection.getId());
        return new SectionDto(newSection);
    }

    @Override
    @Transactional
    public SectionDto createRevision(String id, RevisionCreationDto revisionContent, String userId)
            throws NotFoundException, ForbiddenException {
        Section section = sectionRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Section " + id + " not found"));
        List<Revision> revisions = section.getRevisions();

        if (this.writeDisabled(section, userId)) {
            throw new ForbiddenException("User " + userId + " does not have permission to edit section " + id);
        }

        Revision revision = new Revision(revisionContent);

        revisions.add(revision);
        section.setRevisions(revisions);
        section.setLatestRevision(revision);
        sectionRepository.flush();
        this.logger.info("User {} created revision {}", userId, revision.getId());
        return new SectionDto(section);
    }

    @Override
    @Transactional
    public void deleteSection(String id, String userId) throws NotFoundException, NotAllowedException,
            ForbiddenException {
        Section section = sectionRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Section " + id + " not found"));

        if (this.writeDisabled(section, userId)) {
            throw new ForbiddenException("User " + userId + " does not have permission to delete section " + id);
        }

        if (section.getDepth() == 0) {
            throw new NotAllowedException("Cannot delete root section " + id);
        }

        section.delete();
        sectionRepository.save(section);
        this.logger.info("User {} deleted section {}", userId, section.getId());
    }

    private boolean writeDisabled(Section section, String userId) {
        boolean isAdmin = roleChecker.isAdmin(servletRequest);
        return !wikiAccessPolicy.canManageOwnedResource(section.getCreatedBy(), userId, isAdmin);
    }

    private boolean createDisabled(Section section, String userId) {
        Article article = section.getArticle();
        boolean isPubliclyEditable = Objects.nonNull(article) ? article.getIsPubliclyEditable() : false;
        boolean isAdmin = roleChecker.isAdmin(servletRequest);
        return !wikiAccessPolicy.canCreateSection(section.getCreatedBy(), userId, isAdmin, isPubliclyEditable);
    }

    private boolean readAnyDisabled(String article_id, String userId) {
        Article article = this.articleRepository.getReferenceById(article_id);
        boolean isAdmin = roleChecker.isAdmin(servletRequest);
        return !wikiAccessPolicy.canReadArticle(article.getIsPrivate(), article.getCreatedBy(), userId, isAdmin);
    }

    private boolean readPublicDisabled(String article_id) {
        Article article = this.articleRepository.getReferenceById(article_id);
        return article.getIsPrivate();
    }

    public SectionDto sectionProjectionToDto(SectionProjection proj) {
        return new SectionDto(proj.getId(), proj.getLatestRevision(), proj.getSuperSection(), proj.getSectionOrder(),
                proj.getDepth(), proj.getCreatedBy(), proj.getArticle(), proj.getText(), proj.getTitle());
    }

    private List<SectionDto> getSectionList(String sectionId, SectionPaginationDto page) throws NotFoundException {
        int start = page.getPage() * page.getPageSize();
        int end = (page.getPage() + 1) * page.getPageSize();
        List<SectionProjection> sectionProjectionList = sectionRepository.findRecursiveById(sectionId,
                page.getLimit(), page.getInitDepth(), start, end);

        if (sectionProjectionList.isEmpty()) {
            throw new NotFoundException("Section not found");
        }

        return sectionProjectionList.stream().map(this::sectionProjectionToDto).toList();
    }
}
