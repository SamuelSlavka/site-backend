package com.backend.api.wiki.api;

import com.backend.api.core.model.PaginationDto;
import com.backend.api.wiki.application.ArticleApplicationService;
import com.backend.api.security.error.ForbiddenException;
import com.backend.api.wiki.domain.exception.NotFoundException;
import com.backend.api.wiki.api.dto.ArticleCreationDto;
import com.backend.api.wiki.api.dto.ArticleListItemDto;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

import static org.springframework.web.bind.annotation.RequestMethod.PUT;

/**
 * Article controller that provides crud actions on Article entity
 */
@RestController
@RequestMapping(path = "/api/v1/articles")
public class ArticleController {
    private final ArticleApplicationService articleApplicationService;

    public ArticleController(ArticleApplicationService articleApplicationService) {
        this.articleApplicationService = articleApplicationService;
    }

    /**
     * Get endpoint that fetches list of articles
     *
     * @param page      page offset from which the articles should come
     * @param pageSize  number of items to return
     * @param principal autowired keycloak auth principal with user data
     * @return returns body of HTTP response with list of articles
     */
    @GetMapping
    public List<ArticleListItemDto> getArticles(@Valid @RequestParam Integer page,
                                                @Valid @RequestParam Integer pageSize,
                                                @AuthenticationPrincipal Jwt principal) {
        PaginationDto pagination = new PaginationDto(page, pageSize);
        if (Objects.nonNull(principal)) {
            String userId = principal.getSubject();
            return articleApplicationService.getUserArticles(pagination, userId);

        } else {
            return articleApplicationService.getPublicArticles(pagination);
        }
    }

    /**
     * Post endpoint that creates an article
     *
     * @param request   object in HTTP request body containing article title and isPrivate flag
     * @param principal autowired keycloak auth principal with user data
     * @return returns newly created article
     */
    @PostMapping
    public ArticleListItemDto createArticle(@Valid @RequestBody ArticleCreationDto request,
                                            @AuthenticationPrincipal Jwt principal) {
        String userId = principal.getSubject();
        return articleApplicationService.createArticle(request, userId);
    }

    /**
     * Put endpoint for editing articles
     *
     * @param articleId uid of the article to be edited
     * @param request   obj in HTTP body containing article title and isPrivate flag
     * @param principal autowired keycloak auth principal with user data
     * @return returns newly created article
     * @throws NotFoundException  thrown if the article is not found
     * @throws ForbiddenException thrown if the user doesn't have sufficient rights
     */
    @RequestMapping(value = {"{articleId}"}, method = PUT)
    public ArticleListItemDto editArticle(@Valid @PathVariable("articleId") String articleId,
                                          @Valid @RequestBody ArticleCreationDto request,
                                          @AuthenticationPrincipal Jwt principal) {
        String userId = principal.getSubject();
        return articleApplicationService.editArticle(articleId, request, userId);
    }

    /**
     * Delete endpoint that soft deletes the specified article
     *
     * @param articleId the id of article that should be deleted
     * @param principal autowired keycloak auth principal with user data
     * @throws NotFoundException  thrown if the article is not found
     * @throws ForbiddenException thrown if the user doesn't have sufficient rights
     */
    @DeleteMapping(path = "/{articleId}")
    public void deleteArticle(@Valid @PathVariable("articleId") String articleId,
                              @AuthenticationPrincipal Jwt principal) {
        String userId = principal.getSubject();
        articleApplicationService.deleteArticle(articleId, userId);
    }
}
