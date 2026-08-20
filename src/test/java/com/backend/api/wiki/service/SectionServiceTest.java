package com.backend.api.wiki.application;

import com.backend.api.core.security.RoleChecker;
import com.backend.api.modules.wiki.domain.WikiAccessPolicy;
import com.backend.api.security.auth.SecurityRoles;
import com.backend.api.security.error.ForbiddenException;
import com.backend.api.wiki.domain.Article;
import com.backend.api.wiki.domain.Section;
import com.backend.api.wiki.domain.exception.NotAllowedException;
import com.backend.api.wiki.domain.exception.NotFoundException;
import com.backend.api.wiki.api.dto.RevisionCreationDto;
import com.backend.api.wiki.api.dto.SectionDto;
import com.backend.api.wiki.api.dto.SectionPaginationDto;
import com.backend.api.wiki.infrastructure.SectionProjection;
import com.backend.api.wiki.infrastructure.SectionProjectionImpl;
import com.backend.api.wiki.infrastructure.ArticleRepository;
import com.backend.api.wiki.infrastructure.SectionRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SectionServiceTest {
    final String articleId = "article-id";
    final String privateArticleId = "private-article-id";
    final String sectionId = "section-id";
    final String userId = "user-id";
    final Integer limit = 10;
    Section section;
    SectionDto sectionDto;
    SectionProjection projection;
    Article article;
    Article privateArticle;
    RevisionCreationDto revisionCreation;
    SectionPaginationDto page;

    @Mock
    private ArticleRepository articleRepository;

    @Mock
    private SectionRepository sectionRepository;

    @Mock
    private HttpServletRequest servletRequest;
    private SectionApplicationServiceImpl sectionService;

    @BeforeEach
    public void setUp() {
        page = new SectionPaginationDto(0, 10, 10, 0);
        sectionService = new SectionApplicationServiceImpl(articleRepository, sectionRepository, servletRequest,
                new RoleChecker(), new WikiAccessPolicy());
        projection = new SectionProjectionImpl(sectionId, "rev", "super", 0, 0, userId, articleId, "text", "title");
        sectionDto = sectionService.sectionProjectionToDto(projection);
        article = Article.builder().id(articleId).isPrivate(false).isPubliclyEditable(false).build();
        article.create(userId);
        revisionCreation = new RevisionCreationDto("title", "text");
        section = Section.builder().depth(0).sectionOrder(0).subsections(new HashSet<>()).id(sectionId).article(article)
                .revisions(new ArrayList<>()).build();
        section.create(userId);
        privateArticle = Article.builder().id(privateArticleId).isPrivate(true).build();

        privateArticle.create(userId);
    }

    private void setAdmin(boolean admin) {
        when(servletRequest.isUserInRole(SecurityRoles.ADMIN.name())).thenReturn(admin);
    }

    @Test
    @DisplayName("Get public section")
    void getPublicSection() throws ForbiddenException, NotFoundException {
        when(sectionRepository.findRecursiveById(sectionId, limit, 0, 0, 10)).thenReturn(List.of(projection));
        when(articleRepository.getReferenceById(articleId)).thenReturn(article);

        List<SectionDto> sections = this.sectionService.getPublicSection(sectionId, page);

        assertEquals(sectionDto, sections.get(0));
        verify(sectionRepository, times(1)).findRecursiveById(sectionId, limit, 0, 0, 10);
    }

    @Test
    @DisplayName("Get private section from public endpoint as admin")
    void getPublicSectionPrivateArticleAdmin() throws ForbiddenException, NotFoundException {
        when(sectionRepository.findRecursiveById(sectionId, limit, 0, 0, 10)).thenReturn(List.of(projection));
        setAdmin(true);

        when(articleRepository.getReferenceById(articleId)).thenReturn(article);

        List<SectionDto> sections = this.sectionService.getPublicSection(sectionId, page);

        assertEquals(sectionDto, sections.get(0));
        verify(sectionRepository, times(1)).findRecursiveById(sectionId, limit, 0, 0, 10);
    }


    @Test
    @DisplayName("Get unknown public section")
    void notFoundPublicSection() {
        when(sectionRepository.findRecursiveById(sectionId, limit, 0, 0, 10)).thenReturn(List.of(projection));
        when(articleRepository.getReferenceById(articleId)).thenReturn(article);
        assertThrows(NotFoundException.class, () -> this.sectionService.getPublicSection("other-id", page));
        verify(sectionRepository, times(1)).findRecursiveById("other-id", limit, 0, 0, 10);
    }

    @Test
    @DisplayName("Get unknown public section")
    void notAllowedPublicSection() {
        when(sectionRepository.findRecursiveById(sectionId, limit, 0, 0, 10)).thenReturn(List.of(projection));
        when(articleRepository.getReferenceById(articleId)).thenReturn(privateArticle);
        assertThrows(ForbiddenException.class, () -> this.sectionService.getPublicSection(sectionId, page));
        verify(sectionRepository, times(1)).findRecursiveById(sectionId, limit, 0, 0, 10);
    }

    @Test
    @DisplayName("Get private section as logged")
    void getPrivateSection() throws ForbiddenException, NotFoundException {
        when(sectionRepository.findRecursiveById(sectionId, limit, 0, 0, 10)).thenReturn(List.of(projection));
        when(articleRepository.getReferenceById(articleId)).thenReturn(privateArticle);

        List<SectionDto> sections = this.sectionService.getSection(sectionId, userId, page);

        assertEquals(sectionDto, sections.get(0));
        verify(sectionRepository, times(1)).findRecursiveById(sectionId, limit, 0, 0, 10);
    }

    @Test
    @DisplayName("Get public section as logged")
    void getPublicSectionLogged() throws ForbiddenException, NotFoundException {
        when(sectionRepository.findRecursiveById(sectionId, limit, 0, 0, 10)).thenReturn(List.of(projection));
        when(articleRepository.getReferenceById(articleId)).thenReturn(article);

        List<SectionDto> sections = this.sectionService.getSection(sectionId, userId, page);

        assertEquals(sectionDto, sections.get(0));
        verify(sectionRepository, times(1)).findRecursiveById(sectionId, limit, 0, 0, 10);
    }

    @Test
    @DisplayName("Get public section as other logged")
    void getPublicSectionAsOtherUser() throws ForbiddenException, NotFoundException {
        when(sectionRepository.findRecursiveById(sectionId, limit, 0, 0, 10)).thenReturn(List.of(projection));

        Article privateArt = Article.builder().id(privateArticleId).isPrivate(false).build();
        privateArt.create("other-user");

        when(articleRepository.getReferenceById(articleId)).thenReturn(privateArt);

        List<SectionDto> sections = this.sectionService.getSection(sectionId, userId, page);

        assertEquals(sectionDto, sections.get(0));
        verify(sectionRepository, times(1)).findRecursiveById(sectionId, limit, 0, 0, 10);
    }


    @Test
    @DisplayName("Get private section as other logged")
    void getPrivateSectionAsOtherUser() {
        when(sectionRepository.findRecursiveById(sectionId, limit, 0, 0, 10)).thenReturn(List.of(projection));

        Article privateArt = Article.builder().id(privateArticleId).isPrivate(true).build();
        privateArt.create("other-user");

        when(articleRepository.getReferenceById(articleId)).thenReturn(privateArt);
        assertThrows(ForbiddenException.class, () -> this.sectionService.getSection(sectionId, userId, page));

        verify(sectionRepository, times(1)).findRecursiveById(sectionId, limit, 0, 0, 10);
    }


    @Test
    @DisplayName("Get private section as logged admin")
    void getPrivateSectionAsOtherAdmin() throws ForbiddenException, NotFoundException {
        when(sectionRepository.findRecursiveById(sectionId, limit, 0, 0, 10)).thenReturn(List.of(projection));
        setAdmin(true);

        Article privateArt = Article.builder().id(privateArticleId).isPrivate(true).build();
        privateArt.create("other-user");

        when(articleRepository.getReferenceById(articleId)).thenReturn(privateArt);

        List<SectionDto> sections = this.sectionService.getSection(sectionId, userId, page);

        assertEquals(sectionDto, sections.get(0));
        verify(sectionRepository, times(1)).findRecursiveById(sectionId, limit, 0, 0, 10);
    }

    @Test
    @DisplayName("Get public section as logged admin")
    void getPublicSectionAsOtherAdmin() throws ForbiddenException, NotFoundException {
        when(sectionRepository.findRecursiveById(sectionId, limit, 0, 0, 10)).thenReturn(List.of(projection));
        setAdmin(true);

        Article privateArt = Article.builder().id(privateArticleId).isPrivate(false).build();
        privateArt.create("other-user");

        when(articleRepository.getReferenceById(articleId)).thenReturn(privateArt);

        List<SectionDto> sections = this.sectionService.getSection(sectionId, userId, page);

        assertEquals(sectionDto, sections.get(0));
        verify(sectionRepository, times(1)).findRecursiveById(sectionId, limit, 0, 0, 10);
    }


    @Test
    @DisplayName("Create subsection as article creator")
    void createSubSection() throws ForbiddenException, NotFoundException {
        setAdmin(false);
        when(sectionRepository.findByIdAndDeletedFalse(sectionId)).thenReturn(Optional.ofNullable(section));

        Article privateArt = Article.builder().id(articleId).isPrivate(true).isPubliclyEditable(false).build();
        privateArt.create(userId);

        when(articleRepository.getReferenceById(articleId)).thenReturn(privateArt);

        SectionDto res = this.sectionService.createSubSection(sectionId, revisionCreation, userId);

        assertEquals(revisionCreation.getTitle(), res.getTitle());
        verify(sectionRepository, times(1)).findByIdAndDeletedFalse(sectionId);
        verify(sectionRepository, times(1)).flush();
    }

    @Test
    @DisplayName("Create subsection as other")
    void createSubSectionAsOther() {
        setAdmin(false);

        Article privateArt = Article.builder().id(articleId).isPrivate(true).isPubliclyEditable(false).build();
        privateArt.create(userId);
        section.setArticle(privateArt);

        when(sectionRepository.findByIdAndDeletedFalse(sectionId)).thenReturn(Optional.ofNullable(section));
        when(articleRepository.getReferenceById(articleId)).thenReturn(privateArt);

        assertThrows(ForbiddenException.class, () -> this.sectionService.createSubSection(sectionId, revisionCreation
                , "other-user"));
        verify(sectionRepository, times(1)).findByIdAndDeletedFalse(sectionId);
        verify(sectionRepository, times(0)).flush();
    }

    @Test
    @DisplayName("Create subsection as admin")
    void createSubSectionAsAdmin() throws ForbiddenException, NotFoundException {
        setAdmin(true);
        when(sectionRepository.findByIdAndDeletedFalse(sectionId)).thenReturn(Optional.ofNullable(section));

        Article privateArt = Article.builder().id(articleId).isPrivate(true).isPubliclyEditable(false).build();
        privateArt.create(userId);

        when(articleRepository.getReferenceById(articleId)).thenReturn(privateArt);

        SectionDto res = this.sectionService.createSubSection(sectionId, revisionCreation, userId);

        assertEquals(revisionCreation.getTitle(), res.getTitle());
        verify(sectionRepository, times(1)).findByIdAndDeletedFalse(sectionId);
        verify(sectionRepository, times(1)).flush();
    }


    @Test
    @DisplayName("Create revision as article creator")
    void createRevision() throws ForbiddenException, NotFoundException {
        setAdmin(false);
        when(sectionRepository.findByIdAndDeletedFalse(sectionId)).thenReturn(Optional.ofNullable(section));

        Article privateArt = Article.builder().id(articleId).isPrivate(true).build();
        privateArt.create(userId);

        when(articleRepository.getReferenceById(articleId)).thenReturn(privateArt);

        SectionDto res = this.sectionService.createRevision(sectionId, revisionCreation, userId);

        assertEquals(revisionCreation.getTitle(), res.getTitle());
        verify(sectionRepository, times(1)).findByIdAndDeletedFalse(sectionId);
        verify(sectionRepository, times(1)).flush();
    }

    @Test
    @DisplayName("Delete subsection as article creator")
    void deleteSection() throws ForbiddenException, NotAllowedException, NotFoundException {
        setAdmin(false);

        section.setDepth(1);
        when(sectionRepository.findByIdAndDeletedFalse(sectionId)).thenReturn(Optional.ofNullable(section));

        Article privateArt = Article.builder().id(articleId).isPrivate(true).build();
        privateArt.create(userId);

        when(articleRepository.getReferenceById(articleId)).thenReturn(privateArt);

        this.sectionService.deleteSection(sectionId, userId);

        assertTrue(section.isDeleted());
        verify(sectionRepository, times(1)).findByIdAndDeletedFalse(sectionId);
    }

    @Test
    @DisplayName("Delete top level section")
    void deleteSectionTooDeep() {
        setAdmin(false);
        when(sectionRepository.findByIdAndDeletedFalse(sectionId)).thenReturn(Optional.ofNullable(section));

        Article privateArt = Article.builder().id(articleId).isPrivate(true).build();
        privateArt.create(userId);

        when(articleRepository.getReferenceById(articleId)).thenReturn(privateArt);
        assertThrows(NotAllowedException.class, () -> this.sectionService.deleteSection(sectionId, userId));
        assertFalse(section.isDeleted());
        verify(sectionRepository, times(1)).findByIdAndDeletedFalse(sectionId);
    }
}