package com.eventsphere.security;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.core.convert.converter.Converter;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Maps a Supabase {@link Jwt} to a {@link JwtAuthenticationToken}, reading the subject as the
 * Supabase user UUID and resolving authorities from {@code app_metadata} / {@code user_metadata}
 * (and standard claims when present).
 */
@Component
public class SupabaseJwtAuthConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private static final String CLAIM_APP_METADATA = "app_metadata";
    private static final String CLAIM_USER_METADATA = "user_metadata";
    private static final String CLAIM_ROLE = "role";
    private static final String METADATA_ROLES = "roles";

    @Override
    public AbstractAuthenticationToken convert(@NonNull Jwt jwt) {
        String principal = Objects.requireNonNullElse(jwt.getSubject(), "");
        Collection<GrantedAuthority> authorities = extractAuthorities(jwt);
        return new JwtAuthenticationToken(jwt, authorities, principal);
    }

    private Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
        Set<String> roles = new LinkedHashSet<>();

        Map<String, Object> appMeta = readObjectMap(jwt.getClaim(CLAIM_APP_METADATA));
        Map<String, Object> userMeta = readObjectMap(jwt.getClaim(CLAIM_USER_METADATA));

        addRolesFromMetadata(appMeta, roles);
        addRolesFromMetadata(userMeta, roles);

        String topLevelRole = jwt.getClaimAsString(CLAIM_ROLE);
        if (topLevelRole != null && !topLevelRole.isBlank()) {
            roles.add(topLevelRole);
        }

        return roles.stream()
                .map(SupabaseJwtAuthConverter::toAuthority)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> readObjectMap(Object claim) {
        if (claim instanceof Map<?, ?> map) {
            return (Map<String, Object>) map;
        }
        return Collections.emptyMap();
    }

    private static void addRolesFromMetadata(Map<String, Object> metadata, Set<String> roles) {
        Object raw = metadata.get(METADATA_ROLES);
        if (raw == null) {
            return;
        }
        if (raw instanceof Collection<?> coll) {
            coll.stream()
                    .filter(Objects::nonNull)
                    .map(Object::toString)
                    .filter(s -> !s.isBlank())
                    .forEach(roles::add);
            return;
        }
        if (raw instanceof String s && !s.isBlank()) {
            roles.add(s);
            return;
        }
        roles.add(raw.toString());
    }

    private static GrantedAuthority toAuthority(String role) {
        String normalized = role.trim().toUpperCase();
        if (!normalized.startsWith("ROLE_")) {
            normalized = "ROLE_" + normalized;
        }
        return new SimpleGrantedAuthority(normalized);
    }
}
