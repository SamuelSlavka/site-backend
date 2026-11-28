package com.backend.api.wiki.service;

import com.backend.api.core.entity.OwnedEntity;
import com.backend.api.wiki.entity.Article;
import com.backend.api.wiki.entity.Section;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * The single place that decides who may read or change wiki content.
 * Admins may do anything; owners may change their own content; anyone may read non-private articles.
 */
@Component
public class WikiPermissions {
    static final String ADMIN_AUTHORITY = "ROLE_ADMIN";

    /** Whether the current request is authenticated with the Keycloak ADMIN realm role. */
    public boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream().anyMatch(a -> ADMIN_AUTHORITY.equals(a.getAuthority()));
    }

    /** Edit or delete an article, section or revision. */
    public boolean canModify(OwnedEntity entity, String userId) {
        return isAdmin() || isOwner(entity, userId);
    }

    /** Add a subsection under {@code parent}. */
    public boolean canAddSubsection(Section parent, String userId) {
        Article article = parent.getArticle();
        boolean publiclyEditable = article != null && Boolean.TRUE.equals(article.getIsPubliclyEditable());
        return publiclyEditable || canModify(parent, userId);
    }

    /** Read an article's content; {@code userId} is null for anonymous requests. */
    public boolean canRead(Article article, String userId) {
        if (!Boolean.TRUE.equals(article.getIsPrivate())) {
            return true;
        }
        return userId != null && canModify(article, userId);
    }

    private static boolean isOwner(OwnedEntity entity, String userId) {
        return userId != null && Objects.equals(entity.getCreatedBy(), userId);
    }
}
