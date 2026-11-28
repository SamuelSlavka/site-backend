package com.backend.api.wiki.service;

import com.backend.api.wiki.entity.Article;
import com.backend.api.wiki.entity.Section;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.HashSet;

import static org.assertj.core.api.Assertions.assertThat;

class WikiPermissionsTest {
    private final WikiPermissions permissions = new WikiPermissions();

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    private static void signInWithRoles(String... authorities) {
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("user", null, authorities));
    }

    private static Article article(String owner, boolean isPrivate, boolean publiclyEditable) {
        Article article = Article.builder().isPrivate(isPrivate).isPubliclyEditable(publiclyEditable).build();
        article.create(owner);
        return article;
    }

    @Test
    void adminRoleIsReadFromSecurityContext() {
        assertThat(permissions.isAdmin()).isFalse();
        signInWithRoles("ROLE_USER");
        assertThat(permissions.isAdmin()).isFalse();
        signInWithRoles("ROLE_USER", "ROLE_ADMIN");
        assertThat(permissions.isAdmin()).isTrue();
    }

    @Test
    void onlyOwnerOrAdminMayModify() {
        Article article = article("owner", false, false);
        assertThat(permissions.canModify(article, "owner")).isTrue();
        assertThat(permissions.canModify(article, "someone-else")).isFalse();
        assertThat(permissions.canModify(article, null)).isFalse();

        signInWithRoles("ROLE_ADMIN");
        assertThat(permissions.canModify(article, "someone-else")).isTrue();
    }

    @Test
    void privateArticlesAreReadableOnlyByOwnerOrAdmin() {
        Article publicArticle = article("owner", false, false);
        Article privateArticle = article("owner", true, false);

        assertThat(permissions.canRead(publicArticle, null)).isTrue();
        assertThat(permissions.canRead(privateArticle, null)).isFalse();
        assertThat(permissions.canRead(privateArticle, "someone-else")).isFalse();
        assertThat(permissions.canRead(privateArticle, "owner")).isTrue();

        signInWithRoles("ROLE_ADMIN");
        assertThat(permissions.canRead(privateArticle, "someone-else")).isTrue();
    }

    @Test
    void publiclyEditableArticlesAcceptSubsectionsFromAnyone() {
        Section closed = Section.builder().article(article("owner", false, false)).subsections(new HashSet<>()).build();
        closed.create("owner");
        Section open = Section.builder().article(article("owner", false, true)).subsections(new HashSet<>()).build();
        open.create("owner");

        assertThat(permissions.canAddSubsection(closed, "someone-else")).isFalse();
        assertThat(permissions.canAddSubsection(closed, "owner")).isTrue();
        assertThat(permissions.canAddSubsection(open, "someone-else")).isTrue();
    }
}
