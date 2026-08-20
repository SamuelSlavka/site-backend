package com.backend.api.wiki.application;

import com.backend.api.core.model.PaginationDto;
import com.backend.api.security.error.ForbiddenException;
import com.backend.api.wiki.domain.exception.NotFoundException;
import com.backend.api.wiki.api.dto.ArticleCreationDto;
import com.backend.api.wiki.api.dto.ArticleListItemDto;

import java.util.List;

/**
 * Application service for article manipulation
 */
public interface ArticleApplicationService {
    List<ArticleListItemDto> getPublicArticles(PaginationDto page);
    List<ArticleListItemDto> getUserArticles(PaginationDto page, String userId);
    ArticleListItemDto createArticle(ArticleCreationDto request, String userId);
    void deleteArticle(String articleId, String userId) throws NotFoundException, ForbiddenException;
    ArticleListItemDto editArticle(String id, ArticleCreationDto data, String userId) throws NotFoundException, ForbiddenException;
}
