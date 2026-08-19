package com.backend.api.security.auth;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtRealmRoleConverterTest {

    private final JwtRealmRoleConverter converter = new JwtRealmRoleConverter();

    @Test
    void convertsRealmRolesToAuthorities() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claim("realm_access", Map.of("roles", List.of("ADMIN", "USER")))
                .build();

        Collection<GrantedAuthority> result = converter.convert(jwt);

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority())));
        assertTrue(result.stream().anyMatch(a -> "ROLE_USER".equals(a.getAuthority())));
    }

    @Test
    void returnsEmptyWhenRealmAccessIsMissing() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claim("sub", "user")
                .build();

        Collection<GrantedAuthority> result = converter.convert(jwt);

        assertTrue(result.isEmpty());
    }

    @Test
    void ignoresNonStringRoles() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claim("realm_access", Map.of("roles", List.of("ADMIN", 123)))
                .build();

        Collection<GrantedAuthority> result = converter.convert(jwt);

        assertEquals(1, result.size());
        assertTrue(result.stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority())));
    }
}
