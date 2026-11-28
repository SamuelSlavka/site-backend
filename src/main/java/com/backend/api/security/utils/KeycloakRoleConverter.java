package com.backend.api.security.utils;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import static java.util.Collections.emptyList;
import static java.util.Collections.emptyMap;

/**
 * Maps Keycloak realm roles ({@code realm_access.roles}) to Spring authorities, e.g. ADMIN -> ROLE_ADMIN.
 */
public class KeycloakRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    @Override
    public Collection<GrantedAuthority> convert(final Jwt jwt) {
        @SuppressWarnings("unchecked")
        final Map<String, List<String>> realmAccess =
                (Map<String, List<String>>) jwt.getClaims().getOrDefault("realm_access", emptyMap());
        return realmAccess.getOrDefault("roles", emptyList()).stream()
                .<GrantedAuthority>map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .toList();
    }

    public enum rolesEnum {ADMIN, USER}
}
