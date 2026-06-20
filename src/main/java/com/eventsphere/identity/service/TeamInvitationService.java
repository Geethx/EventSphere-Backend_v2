package com.eventsphere.identity.service;

import com.eventsphere.identity.entity.Tenant;
import com.eventsphere.identity.repository.TenantRepository;
import com.eventsphere.identity.entity.Role;
import com.eventsphere.identity.entity.User;
import com.eventsphere.identity.entity.UserStatus;
import com.eventsphere.identity.repository.UserRepository;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TeamInvitationService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final SupabaseInviteClient supabaseInviteClient;
    private final org.springframework.context.ApplicationEventPublisher eventPublisher;

    public TeamInvitationService(
            UserRepository userRepository,
            TenantRepository tenantRepository,
            SupabaseInviteClient supabaseInviteClient,
            org.springframework.context.ApplicationEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.tenantRepository = tenantRepository;
        this.supabaseInviteClient = supabaseInviteClient;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Invites {@link Role#CO_ORGANIZER} / {@link Role#GATE_SCANNER} members (by an {@link Role#ORGANIZER}) or a
     * {@link Role#TENANT_ADMIN} (by a {@link Role#SUPER_ADMIN}) into a tenant.
     *
     * <p><strong>Supabase side (must run server-side with the service role):</strong>
     *
     * <ul>
     *   <li>Call GoTrue Admin {@code inviteUserByEmail} — REST equivalent: {@code POST /auth/v1/invite} with
     *       headers {@code apikey: SERVICE_ROLE_KEY} and {@code Authorization: Bearer SERVICE_ROLE_KEY}.</li>
     *   <li>Supabase sends the invite email; the user sets a password (or completes magic link flow) per your Auth
     *       settings.</li>
     *   <li>The JSON response includes {@code id} — the new {@code auth.users.id}. That value is the canonical
     *       primary key for {@link com.eventsphere.identity.entity.User} in this database.</li>
     * </ul>
     *
     * <p>This method calls {@link SupabaseInviteClient#inviteUserByEmail(String)} first, then mirrors the invited
     * identity locally with {@link UserStatus#PENDING} until the user finishes onboarding (your frontend can call
     * {@link UserService#registerUser} again with {@link UserStatus#ACTIVE} or a dedicated activation endpoint if
     * you prefer).
     *
     * <p><strong>Note:</strong> The Supabase “Management API” is for project/platform operations; user invitations
     * use the <em>Auth Admin</em> API (service role), not the Management API.
     */
    @Transactional
    public UUID inviteTeamMember(String email, Role role, UUID tenantId, UUID inviterId) {
        User inviter = userRepository
                .findWithDetailsById(inviterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Unknown inviter"));

        Tenant tenant = resolveTenantForInvite(role, tenantId, inviter);

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User with this email already exists");
        }

        SupabaseInviteResult inviteResult;
        try {
            // Triggers Supabase admin API to send invite email and generate an auth user
            inviteResult = supabaseInviteClient.inviteUserByEmail(normalizedEmail);
        } catch (IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, ex.getMessage(), ex);
        }

        UUID supabaseUserId = inviteResult.userId();
        if (userRepository.existsById(supabaseUserId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User id returned by Supabase already exists");
        }

        User invited = new User();
        invited.setId(supabaseUserId);
        invited.setEmail(normalizedEmail);
        invited.setFullName(null);
        invited.setPhone(null);
        invited.setRole(role);
        invited.setTenant(tenant);
        invited.setInvitedBy(inviterId);
        invited.setStatus(UserStatus.PENDING);
        invited.setAttendeeProfile(null);
        invited.setOrganizerProfile(null);

        userRepository.save(invited);
        
        String inviterName = inviter.getFullName() != null && !inviter.getFullName().isBlank() 
                ? inviter.getFullName() : "A platform administrator";
        eventPublisher.publishEvent(new com.eventsphere.notifications.event.InvitationSentEvent(
                normalizedEmail, inviteResult.actionLink(), role, inviterName
        ));
        
        return supabaseUserId;
    }

    private Tenant resolveTenantForInvite(Role role, UUID tenantId, User inviter) {
        // Enforces role hierarchy: SUPER_ADMIN -> TENANT_ADMIN -> ORGANIZER -> CO_ORGANIZER/GATE_SCANNER
        if (role == Role.TENANT_ADMIN) {
            if (inviter.getRole() != Role.SUPER_ADMIN) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Only SUPER_ADMIN can invite tenant administrators");
            }
            return tenantRepository
                    .findById(tenantId)
                    .filter(Tenant::isActive)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown or inactive tenant"));
        }
        if (role == Role.ORGANIZER) {
            if (inviter.getRole() != Role.TENANT_ADMIN) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only tenant administrators can invite organizers");
            }
            if (inviter.getTenant() == null || !tenantId.equals(inviter.getTenant().getId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Inviter does not belong to this tenant");
            }
            return inviter.getTenant();
        }
        if (role == Role.CO_ORGANIZER || role == Role.GATE_SCANNER) {
            if (inviter.getRole() != Role.ORGANIZER) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only organizers can invite team members");
            }
            if (inviter.getTenant() == null || !tenantId.equals(inviter.getTenant().getId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Inviter does not belong to this tenant");
            }
            return inviter.getTenant();
        }
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Unsupported role for this invitation (use CO_ORGANIZER, GATE_SCANNER, or TENANT_ADMIN)");
    }
}
