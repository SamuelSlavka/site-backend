package com.backend.api.core.security;

import com.backend.api.security.auth.SecurityRoles;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component
public class RoleChecker {
    public boolean isAdmin(HttpServletRequest request) {
        return request.isUserInRole(SecurityRoles.ADMIN.name());
    }
}
