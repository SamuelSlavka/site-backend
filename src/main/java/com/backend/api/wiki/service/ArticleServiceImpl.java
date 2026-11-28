package com.backend.api.wiki.service;

import com.backend.api.core.error.ForbiddenException;
import com.backend.api.core.error.NotFoundException;
import com.backend.api.core.model.PaginationDto;
import com.backend.api.wiki.entity.Article;
import com.backend.api.wiki.entity.Section;
import com.backend.api.wiki.model.ArticleCreationDto;
import com.backend.api.wiki.model.ArticleListItemDto;
import com.backend.api.wiki.repository.ArticleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ArticleServiceImpl implements ArticleService {
    private static final Logger logger = LoggerFactory.getLogger(ArticleServiceImpl.class);

    private final ArticleRepository articleRepository;
    private final WikiPermissions permissions;

    public ArticleServiceImpl(ArticleRepository articleRepository, WikiPermissions permissions) {
        this.articleRepository = articleRepository;
        this.permissions = permissions;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArticleListItemDto> getPublicArticles(PaginationDto page) {
        return articleToListDto(articleRepository.findPublicArticles(newestFirst(page)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArticleListItemDto> getUserArticles(PaginationDto page, String userId) {
        return articleToListDto(articleRepository.findPrivateArticles(userId, permissions.isAdmin(), newestFirst(page)));
    }

    @Override
    @Transactional
    public ArticleListItemDto createArticle(ArticleCreationDto request, String userId) {
        Section section = new Section(userId);
        Article article = new Article(request, section, userId);
        section.setArticle(article);
        articleRepository.save(article);
        logger.info("User {} created article {}", userId, article.getId());
        return article.getListItemDto();
    }

    @Override
    @Transactional
    public ArticleListItemDto editArticle(String id, ArticleCreationDto data, String userId) {
        Article article = findArticle(id);
        // check before touching the entity: changes to a managed entity are flushed on commit
        if (!permissions.canModify(article, userId)) {
            throw new ForbiddenException("Article edit not allowed");
        }
        article.setTitle(data.getTitle());
        article.setIsPrivate(data.getIsPrivate());
        article.setIsPubliclyEditable(data.getIsPubliclyEditable());
        articleRepository.save(article);
        logger.info("User {} updated article {}", userId, article.getId());
        return article.getListItemDto();
    }

    @Override
    @Transactional
    public void deleteArticle(String articleId, String userId) {
        Article article = findArticle(articleId);
        if (!permissions.canModify(article, userId)) {
            throw new ForbiddenException("Article delete not allowed");
        }
        article.delete();
        articleRepository.save(article);
        logger.info("User {} deleted article {}", userId, article.getId());
    }

    private Article findArticle(String id) {
        return articleRepository.findByIdAndDeletedFalse(id).orElseThrow(() -> new NotFoundException("Article not found"));
    }

    private static Pageable newestFirst(PaginationDto page) {
        return PageRequest.of(page.getPage(), page.getPageSize(), Sort.by("createdAt").descending());
    }

    private static List<ArticleListItemDto> articleToListDto(List<Article> articles) {
        return articles.stream().map(Article::getListItemDto).toList();
    }
}
