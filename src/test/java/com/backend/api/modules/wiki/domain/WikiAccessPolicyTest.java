package com.backend.api.modules.wiki.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WikiAccessPolicyTest {
    private final WikiAccessPolicy policy = new WikiAccessPolicy();

    @Test
    void allowsOwnerToManage() {
        assertTrue(policy.canManageOwnedResource("user-1", "user-1", false));
    }

    @Test
    void allowsAdminToManage() {
        assertTrue(policy.canManageOwnedResource("user-1", "user-2", true));
    }

    @Test
    void deniesOtherUserManage() {
        assertFalse(policy.canManageOwnedResource("user-1", "user-2", false));
    }

    @Test
    void allowsPublicArticleRead() {
        assertTrue(policy.canReadArticle(false, "owner", "other", false));
    }

    @Test
    void deniesPrivateArticleForOtherUser() {
        assertFalse(policy.canReadArticle(true, "owner", "other", false));
    }
}
