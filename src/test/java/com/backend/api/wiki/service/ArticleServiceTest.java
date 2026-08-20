package com.backend.api.wiki.application;

import com.backend.api.core.model.PaginationDto;
import com.backend.api.core.security.RoleChecker;
import com.backend.api.modules.wiki.domain.WikiAccessPolicy;
import com.backend.api.security.auth.SecurityRoles;
import com.backend.api.security.error.ForbiddenException;
import com.backend.api.wiki.domain.Article;
import com.backend.api.wiki.domain.Section;
import com.backend.api.wiki.domain.exception.NotFoundException;
import com.backend.api.wiki.api.dto.ArticleCreationDto;
import com.backend.api.wiki.api.dto.ArticleListItemDto;
import com.backend.api.wiki.infrastructure.ArticleRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {
    final String userId = "user-id";
    final String articleId = "article-id";
    Article article;
    Section section;
    ArticleListItemDto listItem;
    Pageable sortedPage;
    PaginationDto page;
    @Mock
    private HttpServletRequest servletRequest;
    @Mock
    private ArticleRepository articleRepository;
    private ArticleApplicationServiceImpl articleService;

    @BeforeEach
    void setUp() {
        page = new PaginationDto(0, 10);
        articleService = new ArticleApplicationServiceImpl(servletRequest, new RoleChecker(), new WikiAccessPolicy(),
                articleRepository);
        section = Section.builder().id("section-id").build();
        article = Article.builder().id(articleId).section(section).title("title").build();
        article.create(userId);
        listItem = article.getListItemDto();
        sortedPage = PageRequest.of(0, 10, Sort.by("createdAt").descending());
    }

    private void setAdmin(boolean admin) {
        when(servletRequest.isUserInRole(SecurityRoles.ADMIN.name())).thenReturn(admin);
    }

    @Test
    void getPublicArticles() {
        when(articleRepository.findPublicArticles(sortedPage)).thenReturn(List.of(article));
        List<ArticleListItemDto> articles = this.articleService.getPublicArticles(page);

        assertEquals(listItem, articles.get(0));
        verify(articleRepository, times(1)).findPublicArticles(sortedPage);
    }

    @Test
    void getUserArticles() {
        when(articleRepository.findPrivateArticles(userId, false, sortedPage)).thenReturn(List.of(article));
        setAdmin(false);
        List<ArticleListItemDto> articles = this.articleService.getUserArticles(page, userId);

        assertEquals(listItem, articles.get(0));
        verify(articleRepository, times(1)).findPrivateArticles(userId, false, sortedPage);
    }

    @Test
    void getAdminArticles() {
        when(articleRepository.findPrivateArticles(userId, true, sortedPage)).thenReturn(List.of(article));
        setAdmin(true);
        List<ArticleListItemDto> articles = this.articleService.getUserArticles(page, userId);

        assertEquals(listItem, articles.get(0));
        verify(articleRepository, times(1)).findPrivateArticles(userId, true, sortedPage);
    }

    @Test
    void createPublicArticle() {
        ArticleCreationDto art = new ArticleCreationDto("title", false, false);
        ArticleListItemDto createdArt = this.articleService.createArticle(art, userId);

        assertEquals(createdArt.getTitle(), art.getTitle());
        assertEquals(createdArt.getIsPrivate(), false);
        verify(articleRepository, times(1)).save(any(Article.class));
    }

    @Test
    void createPrivateArticle() {
        ArticleCreationDto art = new ArticleCreationDto("title", true, false);
        ArticleListItemDto createdArt = this.articleService.createArticle(art, userId);

        assertEquals(createdArt.getTitle(), art.getTitle());
        assertEquals(createdArt.getIsPrivate(), true);
        verify(articleRepository, times(1)).save(any(Article.class));
    }

    @Test
    void deleteArticle() throws ForbiddenException, NotFoundException {
        when(articleRepository.findByIdAndDeletedFalse(articleId)).thenReturn(Optional.ofNullable(article));
        setAdmin(false);

        this.articleService.deleteArticle(articleId, userId);

        assertTrue(article.isDeleted());
        verify(articleRepository, times(1)).save(any(Article.class));
    }

    @Test
    void deleteArticleAsAdmin() throws ForbiddenException, NotFoundException {
        when(articleRepository.findByIdAndDeletedFalse(articleId)).thenReturn(Optional.ofNullable(article));
        setAdmin(true);

        this.articleService.deleteArticle(articleId, "admin-id");

        assertTrue(article.isDeleted());
        verify(articleRepository, times(1)).save(any(Article.class));
    }

    @Test
    void deleteArticleAsNonOwner() {
        when(articleRepository.findByIdAndDeletedFalse(articleId)).thenReturn(Optional.ofNullable(article));
        setAdmin(false);

        assertThrows(ForbiddenException.class, () -> this.articleService.deleteArticle(articleId, "other-id"));

        assertFalse(article.isDeleted());
        verify(articleRepository, times(0)).save(any(Article.class));
    }

    @Test
    void editArticle() throws ForbiddenException, NotFoundException {
        ArticleCreationDto art = new ArticleCreationDto("title2", false, false);

        when(articleRepository.findByIdAndDeletedFalse(articleId)).thenReturn(Optional.ofNullable(article));
        setAdmin(false);

        ArticleListItemDto created = this.articleService.editArticle(articleId, art, userId);

        assertEquals(created.getTitle(), art.getTitle());
        assertEquals(created.getIsPrivate(), art.getIsPrivate());
        verify(articleRepository, times(1)).save(any(Article.class));
    }

    @Test
    void editArticleAsAdmin() throws ForbiddenException, NotFoundException {
        ArticleCreationDto art = new ArticleCreationDto("title2", false, false);

        when(articleRepository.findByIdAndDeletedFalse(articleId)).thenReturn(Optional.ofNullable(article));
        setAdmin(true);

        ArticleListItemDto created = this.articleService.editArticle(articleId, art, "admin-id");

        assertEquals(created.getTitle(), art.getTitle());
        assertEquals(created.getIsPrivate(), art.getIsPrivate());
        verify(articleRepository, times(1)).save(any(Article.class));
    }

    @Test
    void editArticleAsOtherUser() {
        ArticleCreationDto art = new ArticleCreationDto("title2", false, false);

        when(articleRepository.findByIdAndDeletedFalse(articleId)).thenReturn(Optional.ofNullable(article));
        setAdmin(false);

        assertThrows(ForbiddenException.class, () -> this.articleService.editArticle(articleId, art, "other-user-id"));
        verify(articleRepository, times(0)).save(any(Article.class));
    }
}