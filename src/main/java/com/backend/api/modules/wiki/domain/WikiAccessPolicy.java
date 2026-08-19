package com.backend.api.modules.wiki.domain;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class WikiAccessPolicy {
    public boolean canManageOwnedResource(String resourceOwnerId, String actorId, boolean isAdmin) {
        return isAdmin || isOwner(resourceOwnerId, actorId);
    }

    public boolean canReadArticle(boolean isPrivate, String articleOwnerId, String actorId, boolean isAdmin) {
        if (!isPrivate) {
            return true;
        }
        return isAdmin || isOwner(articleOwnerId, actorId);
    }

    public boolean canCreateSection(String sectionOwnerId, String actorId, boolean isAdmin, boolean isPubliclyEditable) {
        return isPubliclyEditable || isAdmin || isOwner(sectionOwnerId, actorId);
    }

    private boolean isOwner(String resourceOwnerId, String actorId) {
        return Objects.nonNull(resourceOwnerId) && resourceOwnerId.equals(actorId);
    }
}
