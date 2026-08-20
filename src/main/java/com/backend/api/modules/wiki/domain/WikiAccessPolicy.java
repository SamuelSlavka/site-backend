package com.backend.api.modules.wiki.domain;

import org.springframework.stereotype.Component;

@Component
public class WikiAccessPolicy {
    
    public boolean canManageOwnedResource(String resourceOwnerId, String userId, boolean isAdmin) {
        if (isAdmin) {
            return true;
        }
        return resourceOwnerId.equals(userId);
    }
    
    public boolean canReadArticle(boolean isPrivate, String ownerId, String userId, boolean isAdmin) {
        if (!isPrivate) {
            return true;
        }
        if (isAdmin) {
            return true;
        }
        return ownerId.equals(userId);
    }
    
    public boolean canCreateSection(String sectionCreatedBy, String userId, boolean isAdmin, boolean isPubliclyEditable) {
        if (isAdmin) {
            return true;
        }
        if (isPubliclyEditable) {
            return true;
        }
        return sectionCreatedBy.equals(userId);
    }
}
