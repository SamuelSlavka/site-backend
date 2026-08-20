package com.backend.api.wiki.application;

import com.backend.api.core.model.PaginationDto;
import com.backend.api.core.security.RoleChecker;
import com.backend.api.modules.wiki.domain.WikiAccessPolicy;
import com.backend.api.security.error.ForbiddenException;
import com.backend.api.wiki.domain.Article;
import com.backend.api.wiki.domain.Section;
import com.backend.api.wiki.domain.exception.NotFoundException;
import com.backend.api.wiki.api.dto.ArticleCreationDto;
import com.backend.api.wiki.api.dto.ArticleListItemDto;
import com.backend.api.wiki.infrastructure.ArticleRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementation of article application service
 */
@Service
public class ArticleApplicationServiceImpl implements ArticleApplicationService {
    private final Logger logger = LoggerFactory.getLogger(ArticleApplicationServiceImpl.class);
    private final HttpServletRequest servletRequest;
    private final RoleChecker roleChecker;
    private final WikiAccessPolicy wikiAccessPolicy;
    private final ArticleRepository articleRepository;

    public ArticleApplicationServiceImpl(HttpServletRequest servletRequest, RoleChecker roleChecker,
                                        WikiAccessPolicy wikiAccessPolicy, ArticleRepository articleRepository) {
        this.servletRequest = servletRequest;
        this.roleChecker = roleChecker;
        this.wikiAccessPolicy = wikiAccessPolicy;
        this.articleRepository = articleRepository;
    }

    @Override
    @Transactional
    public List<ArticleListItemDto> getPublicArticles(PaginationDto page) {
        Pageable sortedPage = PageRequest.of(page.getPage(), page.getPageSize(), Sort.by("createdAt").descending());
        List<Article> articles = articleRepository.findPublicArticles(sortedPage);
        return articleToListDto(articles);
    }

    @Override
    @Transactional
    public List<ArticleListItemDto> getUserArticles(PaginationDto page, String userId) {
        Pageable sortedPage = PageRequest.of(page.getPage(), page.getPageSize(), Sort.by("createdAt").descending());
        boolean isAdmin = roleChecker.isAdmin(servletRequest);
        List<Article> articles = articleRepository.findPrivateArticles(userId, isAdmin, sortedPage);
        return articleToListDto(articles);
    }

    @Override
    @Transactional
    public ArticleListItemDto createArticle(ArticleCreationDto request, String userId) {
        Section section = new Section(userId);
        Article article = new Article(request, section, userId);
        section.setArticle(article);

        articleRepository.save(article);
        this.logger.info("User {} created article {}", userId, article.getId());
        return article.getListItemDto();
    }

    @Override
    @Transactional
    public ArticleListItemDto editArticle(String id, ArticleCreationDto data, String userId)
            throws NotFoundException, ForbiddenException {
        Article article = articleRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Article " + id + " not found"));
        boolean isAdmin = roleChecker.isAdmin(servletRequest);

        article.setTitle(data.getTitle());
        article.setIsPrivate(data.getIsPrivate());

        if (!wikiAccessPolicy.canManageOwnedResource(article.getCreatedBy(), userId, isAdmin)) {
            throw new ForbiddenException("User " + userId + " does not have permission to edit article " + id);
        }
        this.logger.info("User {} updated article {}", userId, article.getId());
        articleRepository.save(article);
        return article.getListItemDto();
    }

    @Override
    @Transactional
    public void deleteArticle(String articleId, String userId) throws NotFoundException, ForbiddenException {
        Article article = articleRepository.findByIdAndDeletedFalse(articleId)
                .orElseThrow(() -> new NotFoundException("Article not found"));
        boolean isAdmin = roleChecker.isAdmin(servletRequest);

        if (!wikiAccessPolicy.canManageOwnedResource(article.getCreatedBy(), userId, isAdmin)) {
            throw new ForbiddenException("User " + userId + " does not have permission to delete article " + articleId);
        }
        this.logger.info("User {} deleted article {}", userId, article.getId());
        article.delete();
        articleRepository.save(article);
    }

    private List<ArticleListItemDto> articleToListDto(List<Article> articles) {
        return articles.stream().map(Article::getListItemDto).toList();
    }
}
