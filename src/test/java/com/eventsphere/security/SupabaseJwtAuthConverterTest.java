package com.eventsphere.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.eventsphere.identity.entity.Role;
import com.eventsphere.identity.entity.User;
import com.eventsphere.identity.entity.UserStatus;
import com.eventsphere.identity.repository.UserRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

/** Policy 2.1 statement 6: only ACTIVE accounts receive role authorities (fix F3 / action A-10). */
class SupabaseJwtAuthConverterTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final SupabaseJwtAuthConverter converter = new SupabaseJwtAuthConverter(userRepository);

    private AbstractAuthenticationToken convertFor(Role role, UserStatus status) {
        UUID id = UUID.randomUUID();
        User user = new User();
        user.setId(id);
        user.setRole(role);
        user.setStatus(status);
        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        Jwt jwt = Jwt.withTokenValue("test").header("alg", "none").subject(id.toString()).build();
        return converter.convert(jwt);
    }

    @Test
    void activeOrganizerGetsRoleAuthority() {
        assertThat(convertFor(Role.ORGANIZER, UserStatus.ACTIVE).getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_ORGANIZER");
    }

    @ParameterizedTest
    @EnumSource(value = UserStatus.class, names = {"PENDING", "SUSPENDED", "REJECTED"})
    void nonActiveUsersGetNoRoleAuthority(UserStatus status) {
        assertThat(convertFor(Role.ORGANIZER, status).getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .noneMatch(a -> a.startsWith("ROLE_"))
                .containsExactly("STATUS_" + status.name());
    }

    @Test
    void unknownUserGetsNoAuthorities() {
        Jwt jwt = Jwt.withTokenValue("test").header("alg", "none").subject(UUID.randomUUID().toString()).build();
        assertThat(converter.convert(jwt).getAuthorities()).isEmpty();
    }
}
