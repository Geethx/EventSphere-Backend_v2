package com.eventsphere.organizer.gate.service;

import com.eventsphere.organizer.gate.dto.CheckInResponse;
import com.eventsphere.organizer.ticketing.entity.Attendee;
import com.eventsphere.organizer.ticketing.repository.AttendeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Processes gate scanner check-ins.
 * Reads the QR code data (attendeeId) and marks the attendee as checked in.
 */
@Service
@Transactional
public class CheckInCommandService {

    private final AttendeeRepository attendeeRepository;

    public CheckInCommandService(AttendeeRepository attendeeRepository) {
        this.attendeeRepository = attendeeRepository;
    }

    /**
     * Processes a QR-scan check-in for the given attendee ID.
     * Returns full check-in context for the gate scanner UI.
     * If already checked in, returns the previous check-in time and sets alreadyCheckedIn=true.
     */
    public CheckInResponse processCheckIn(UUID attendeeId) {
        Attendee attendee = attendeeRepository.findById(attendeeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid QR code — attendee not found: " + attendeeId));

        boolean alreadyCheckedIn = Boolean.TRUE.equals(attendee.getCheckInStatus());

        if (!alreadyCheckedIn) {
            attendee.setCheckInStatus(true);
            attendee.setCheckInTime(LocalDateTime.now());
            attendeeRepository.save(attendee);
        }

        var booking  = attendee.getBooking();
        var event    = booking.getEvent();
        var tier     = attendee.getTicketTier();

        return new CheckInResponse(
                attendee.getId(),
                attendee.getAttendeeName(),
                attendee.getAttendeeEmail(),
                event.getId(),
                event.getTitle(),
                tier.getName(),
                alreadyCheckedIn,
                true,
                attendee.getCheckInTime(),
                alreadyCheckedIn
                        ? "Already checked in at " + attendee.getCheckInTime()
                        : "Check-in successful"
        );
    }
}
