package com.eventsphere.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.eventsphere.identity.entity.Role;
import com.eventsphere.identity.entity.Tenant;
import com.eventsphere.identity.entity.User;
import com.eventsphere.identity.entity.UserStatus;
import com.eventsphere.identity.repository.UserRepository;
import com.eventsphere.organizer.events.entity.Event;
import com.eventsphere.organizer.events.repository.EventRepository;
import com.eventsphere.organizer.team.entity.Organizer;
import com.eventsphere.organizer.team.entity.TeamMember;
import com.eventsphere.organizer.team.entity.TeamMemberRole;
import com.eventsphere.organizer.team.repository.OrganizerRepository;
import com.eventsphere.organizer.team.repository.TeamMemberRepository;
import com.eventsphere.organizer.ticketing.repository.BookingRepository;
import com.eventsphere.organizer.ticketing.repository.PromoCodeRepository;
import com.eventsphere.organizer.ticketing.repository.TicketTierRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

/** Policy 2.1 statements 4 and 5: ownership and tenant checks (fix F4 / actions A-04..A-09). */
class AuthorizationServiceTest {

    private final EventRepository events = mock(EventRepository.class);
    private final OrganizerRepository organizers = mock(OrganizerRepository.class);
    private final TeamMemberRepository team = mock(TeamMemberRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private final AuthorizationService authz = new AuthorizationService(events, mock(TicketTierRepository.class),
            mock(BookingRepository.class), mock(PromoCodeRepository.class), organizers, team, users);

    private final UUID ownerUserId = UUID.randomUUID();
    private final UUID otherUserId = UUID.randomUUID();
    private final UUID eventId = UUID.randomUUID();
    private Organizer organizer;

    @BeforeEach
    void setUp() {
        organizer = new Organizer(ownerUserId, UUID.randomUUID(), "Club B", "b@uni-b.test");
        organizer.setId(UUID.randomUUID());
        Event event = new Event();
        event.setId(eventId);
        event.setOrganizer(organizer);
        when(events.findById(eventId)).thenReturn(Optional.of(event));
        when(team.findByOrganizerIdAndUserId(any(), any())).thenReturn(Optional.empty());
    }

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    private void signIn(UUID userId, String role) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                userId.toString(), "n/a", List.of(new SimpleGrantedAuthority("ROLE_" + role))));
    }

    @Test
    void ownerOwnsEvent() {
        signIn(ownerUserId, "ORGANIZER");
        assertThat(authz.ownsEvent(eventId)).isTrue();
    }

    @Test
    void otherOrganizerDoesNotOwnEvent() {
        signIn(otherUserId, "ORGANIZER");
        assertThat(authz.ownsEvent(eventId)).isFalse();
    }

    @Test
    void coOrganizerOnTheTeamOwnsEvent() {
        when(team.findByOrganizerIdAndUserId(organizer.getId(), otherUserId))
                .thenReturn(Optional.of(new TeamMember(organizer, otherUserId, TeamMemberRole.CO_ORGANIZER, null)));
        signIn(otherUserId, "CO_ORGANIZER");
        assertThat(authz.ownsEvent(eventId)).isTrue();
    }

    @Test
    void gateScannerOnTheTeamCannotManageEvent() {
        when(team.findByOrganizerIdAndUserId(organizer.getId(), otherUserId))
                .thenReturn(Optional.of(new TeamMember(organizer, otherUserId, TeamMemberRole.GATE_SCANNER, null)));
        signIn(otherUserId, "GATE_SCANNER");
        assertThat(authz.ownsEvent(eventId)).isFalse();
    }

    @Test
    void unknownEventIsDenied() {
        signIn(ownerUserId, "ORGANIZER");
        assertThat(authz.ownsEvent(UUID.randomUUID())).isFalse();
    }

    @Test
    void organizerIdInUrlMustBeTheCaller() {
        when(organizers.findByUserId(ownerUserId)).thenReturn(Optional.of(organizer));
        signIn(otherUserId, "ORGANIZER");
        assertThat(authz.canActAsOrganizer(ownerUserId)).isFalse();
        signIn(ownerUserId, "ORGANIZER");
        assertThat(authz.canActAsOrganizer(ownerUserId)).isTrue();
    }

    @Test
    void tenantAdminOnlyForOwnTenant() {
        Tenant tenantA = new Tenant();
        tenantA.setId(UUID.randomUUID());
        User adminA = new User();
        adminA.setId(otherUserId);
        adminA.setRole(Role.TENANT_ADMIN);
        adminA.setStatus(UserStatus.ACTIVE);
        adminA.setTenant(tenantA);
        when(users.findById(otherUserId)).thenReturn(Optional.of(adminA));
        signIn(otherUserId, "TENANT_ADMIN");
        assertThat(authz.isTenantAdminOf(tenantA.getId())).isTrue();
        assertThat(authz.isTenantAdminOf(UUID.randomUUID())).isFalse();
    }
}
