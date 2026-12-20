package com.eventsphere.security;

import com.eventsphere.identity.repository.UserRepository;
import com.eventsphere.organizer.events.entity.Event;
import com.eventsphere.organizer.events.repository.EventRepository;
import com.eventsphere.organizer.team.entity.Organizer;
import com.eventsphere.organizer.team.entity.TeamMemberRole;
import com.eventsphere.organizer.team.repository.OrganizerRepository;
import com.eventsphere.organizer.team.repository.TeamMemberRepository;
import com.eventsphere.organizer.ticketing.repository.BookingRepository;
import com.eventsphere.organizer.ticketing.repository.PromoCodeRepository;
import com.eventsphere.organizer.ticketing.repository.TicketTierRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Object-level authorization checks for Policy 2.1 (statement 4: ownership checks).
 *
 * <p>Used from {@code @PreAuthorize} expressions, e.g. {@code @PreAuthorize("@authz.ownsEvent(#eventId)")}.
 * Every check resolves the caller from the authenticated JWT subject only; identifiers sent by the
 * client are looked up and compared against the caller, never trusted. Unknown objects are denied.
 */
@Component("authz")
public class AuthorizationService {

    private final EventRepository eventRepository;
    private final TicketTierRepository ticketTierRepository;
    private final BookingRepository bookingRepository;
    private final PromoCodeRepository promoCodeRepository;
    private final OrganizerRepository organizerRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final UserRepository userRepository;

    public AuthorizationService(EventRepository eventRepository,
                                TicketTierRepository ticketTierRepository,
                                BookingRepository bookingRepository,
                                PromoCodeRepository promoCodeRepository,
                                OrganizerRepository organizerRepository,
                                TeamMemberRepository teamMemberRepository,
                                UserRepository userRepository) {
        this.eventRepository = eventRepository;
        this.ticketTierRepository = ticketTierRepository;
        this.bookingRepository = bookingRepository;
        this.promoCodeRepository = promoCodeRepository;
        this.organizerRepository = organizerRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.userRepository = userRepository;
    }

    /** True if the caller is the event's organizer, or an ORGANIZER / CO_ORGANIZER on that organizer's team. */
    @Transactional(readOnly = true)
    public boolean ownsEvent(UUID eventId) {
        if (eventId == null) {
            return false;
        }
        return eventRepository.findById(eventId)
                .map(event -> canManage(event.getOrganizer()))
                .orElse(false);
    }

    /** True if the tier belongs to the given event and the caller owns that event. */
    @Transactional(readOnly = true)
    public boolean ownsTier(UUID eventId, UUID tierId) {
        if (eventId == null || tierId == null) {
            return false;
        }
        return ticketTierRepository.findById(tierId)
                .filter(tier -> tier.getEvent() != null && eventId.equals(tier.getEvent().getId()))
                .map(tier -> canManage(tier.getEvent().getOrganizer()))
                .orElse(false);
    }

    /** True if the caller owns the event the booking belongs to. */
    @Transactional(readOnly = true)
    public boolean ownsBooking(UUID bookingId) {
        if (bookingId == null) {
            return false;
        }
        return bookingRepository.findById(bookingId)
                .map(booking -> booking.getEvent() != null && canManage(booking.getEvent().getOrganizer()))
                .orElse(false);
    }

    /** True if the caller owns the event the promo code belongs to. */
    @Transactional(readOnly = true)
    public boolean ownsPromoCode(UUID promoCodeId) {
        if (promoCodeId == null) {
            return false;
        }
        return promoCodeRepository.findById(promoCodeId)
                .map(promo -> promo.getEvent() != null && canManage(promo.getEvent().getOrganizer()))
                .orElse(false);
    }

    /**
     * For routes keyed by an organizer's user id ({@code /api/v1/organizers/{organizerId}/...}):
     * true if that id is the caller, or the caller manages that organizer's team.
     */
    @Transactional(readOnly = true)
    public boolean canActAsOrganizer(UUID organizerUserId) {
        if (organizerUserId == null) {
            return false;
        }
        Optional<UUID> caller = currentUserId();
        if (caller.isEmpty()) {
            return false;
        }
        if (organizerUserId.equals(caller.get())) {
            return true;
        }
        return organizerRepository.findByUserId(organizerUserId)
                .map(this::canManage)
                .orElse(false);
    }

    /** True if the caller is a TENANT_ADMIN whose own tenant (from the database) is the given tenant. */
    @Transactional(readOnly = true)
    public boolean isTenantAdminOf(UUID tenantId) {
        if (tenantId == null || !hasRole("TENANT_ADMIN")) {
            return false;
        }
        return currentUserId()
                .flatMap(userRepository::findById)
                .map(user -> user.getTenant() != null && tenantId.equals(user.getTenant().getId()))
                .orElse(false);
    }

    /** True if the caller is the TENANT_ADMIN of the tenant that owns the event. */
    @Transactional(readOnly = true)
    public boolean isTenantAdminOfEvent(UUID eventId) {
        if (eventId == null) {
            return false;
        }
        return eventRepository.findById(eventId)
                .map(Event::getTenantId)
                .map(this::isTenantAdminOf)
                .orElse(false);
    }

    // ─── helpers ──────────────────────────────────────────────────────────────

    private boolean canManage(Organizer organizer) {
        if (organizer == null) {
            return false;
        }
        Optional<UUID> caller = currentUserId();
        if (caller.isEmpty()) {
            return false;
        }
        if (caller.get().equals(organizer.getUserId())) {
            return true;
        }
        return teamMemberRepository.findByOrganizerIdAndUserId(organizer.getId(), caller.get())
                .map(member -> member.getRole() == TeamMemberRole.ORGANIZER
                        || member.getRole() == TeamMemberRole.CO_ORGANIZER)
                .orElse(false);
    }

    private Optional<UUID> currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(auth.getName()));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    private boolean hasRole(String role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return false;
        }
        String wanted = "ROLE_" + role;
        for (GrantedAuthority authority : auth.getAuthorities()) {
            if (wanted.equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }
}
