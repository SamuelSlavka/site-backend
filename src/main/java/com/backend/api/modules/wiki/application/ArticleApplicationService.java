package com.backend.api.modules.wiki.application;

import com.backend.api.core.model.PaginationDto;
import com.backend.api.security.error.ForbiddenException;
import com.backend.api.wiki.error.NotFoundException;
import com.backend.api.wiki.model.ArticleCreationDto;
import com.backend.api.wiki.model.ArticleListItemDto;
import com.backend.api.wiki.service.ArticleService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArticleApplicationService {
    private final ArticleService articleService;

    public ArticleApplicationService(ArticleService articleService) {
        this.articleService = articleService;
    }

    public List<ArticleListItemDto> getPublicArticles(PaginationDto page) {
        return articleService.getPublicArticles(page);
    }

    public List<ArticleListItemDto> getUserArticles(PaginationDto page, String userId) {
        return articleService.getUserArticles(page, userId);
    }

    public ArticleListItemDto createArticle(ArticleCreationDto request, String userId) {
        return articleService.createArticle(request, userId);
    }

    public ArticleListItemDto editArticle(String articleId, ArticleCreationDto request, String userId)
            throws NotFoundException, ForbiddenException {
        return articleService.editArticle(articleId, request, userId);
    }

    public void deleteArticle(String articleId, String userId) throws NotFoundException, ForbiddenException {
        articleService.deleteArticle(articleId, userId);
    }
}
