package com.eventsphere.organizer.ticketing.service;

import com.eventsphere.organizer.team.entity.Organizer;
import com.eventsphere.organizer.team.entity.TeamMemberRole;
import com.eventsphere.organizer.team.repository.TeamMemberRepository;
import com.eventsphere.organizer.ticketing.dto.ValidateTicketRequest;
import com.eventsphere.organizer.ticketing.dto.ValidateTicketResponse;
import com.eventsphere.organizer.ticketing.entity.Attendee;
import com.eventsphere.organizer.ticketing.repository.AttendeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.eventsphere.identity.entity.Role;
import com.eventsphere.identity.entity.User;
import com.eventsphere.identity.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class TicketValidationService {

    private final AttendeeRepository attendeeRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final UserRepository userRepository;

    public TicketValidationService(AttendeeRepository attendeeRepository, TeamMemberRepository teamMemberRepository, UserRepository userRepository) {
        this.attendeeRepository = attendeeRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.userRepository = userRepository;
    }

    public ValidateTicketResponse validateAndCheckIn(ValidateTicketRequest request, String currentUserIdStr) {
        UUID currentUserId = UUID.fromString(currentUserIdStr);
        String rawTicketId = request.ticketId();

        // If the scanner read the full QR code format "TICKET:<uuid>|EVENT:<uuid>|TIER:<uuid>"
        if (rawTicketId != null && rawTicketId.startsWith("TICKET:")) {
            int pipeIndex = rawTicketId.indexOf("|");
            if (pipeIndex > 0) {
                rawTicketId = rawTicketId.substring(7, pipeIndex);
            } else {
                rawTicketId = rawTicketId.substring(7);
            }
        }

        UUID ticketId;
        try {
            ticketId = UUID.fromString(rawTicketId);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid ticket ID format: " + rawTicketId);
        }

        Optional<Attendee> attendeeOpt = attendeeRepository.findById(ticketId);

        if (attendeeOpt.isPresent()) {
            return checkInSingleAttendee(attendeeOpt.get(), currentUserId);
        }

        List<Attendee> bookingAttendees = attendeeRepository.findByBookingId(ticketId);
        if (bookingAttendees != null && !bookingAttendees.isEmpty()) {
            // Find the first one not checked in
            Attendee toCheckIn = bookingAttendees.stream()
                    .filter(a -> !Boolean.TRUE.equals(a.getCheckInStatus()))
                    .findFirst()
                    .orElse(bookingAttendees.get(0)); // if all checked in, just use the first to trigger the 'already used' error
            
            return checkInSingleAttendee(toCheckIn, currentUserId);
        }

        throw new IllegalArgumentException("Ticket or Booking not found.");
    }

    private ValidateTicketResponse checkInSingleAttendee(Attendee attendee, UUID currentUserId) {
        Organizer organizer = attendee.getBooking().getEvent().getOrganizer();

        // Check if the user is authorized to scan tickets for this organizer
        if (!organizer.getUserId().equals(currentUserId)) {
            boolean isTeamMember = teamMemberRepository.findByOrganizerIdAndUserId(organizer.getId(), currentUserId).isPresent();
            if (!isTeamMember) {
                User user = userRepository.findById(currentUserId)
                        .orElseThrow(() -> new SecurityException("User not found"));
                if (!(user.getRole() == Role.GATE_SCANNER && organizer.getUserId().equals(user.getInvitedBy()))) {
                    throw new SecurityException("You are not authorized to scan tickets for this event.");
                }
            }
        }

        if (!"CONFIRMED".equalsIgnoreCase(attendee.getBooking().getStatus())) {
            throw new IllegalArgumentException("Booking is not confirmed. Current status: " + attendee.getBooking().getStatus());
        }

        if (Boolean.TRUE.equals(attendee.getCheckInStatus())) {
            throw new IllegalArgumentException("Ticket already used. Checked in at " + attendee.getCheckInTime());
        }

        attendee.setCheckInStatus(true);
        attendee.setCheckInTime(LocalDateTime.now());
        attendeeRepository.save(attendee);

        List<Attendee> siblings = attendeeRepository.findByBookingId(attendee.getBooking().getId());
        long checkedInCount = siblings.stream().filter(a -> Boolean.TRUE.equals(a.getCheckInStatus())).count();
        long total = siblings.size();
        
        String message = total > 1 ? "Valid Pass (" + checkedInCount + " of " + total + " checked in)" : "Valid Ticket";

        return new ValidateTicketResponse(
                attendee.getAttendeeName(),
                attendee.getTicketTier().getName(),
                attendee.getCheckInTime(),
                message
        );
    }
}
