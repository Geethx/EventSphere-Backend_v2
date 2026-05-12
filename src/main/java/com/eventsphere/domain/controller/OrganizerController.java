package com.eventsphere.domain.controller;

import com.eventsphere.domain.Booking;
import com.eventsphere.domain.BookingRepository;
import com.eventsphere.domain.Event;
import com.eventsphere.domain.EventRepository;
import com.eventsphere.domain.RefundRequest;
import com.eventsphere.domain.RefundRequestRepository;
import com.eventsphere.domain.FacultyRepository;
import com.eventsphere.domain.dto.FacultyDto;
import com.eventsphere.identity.entity.User;
import com.eventsphere.identity.repository.UserRepository;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/organizer")
@PreAuthorize("hasAnyRole('ORGANIZER', 'CO_ORGANIZER')")
public class OrganizerController {

    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;
    private final RefundRequestRepository refundRequestRepository;
    private final FacultyRepository facultyRepository;
    private final UserRepository userRepository;

    public OrganizerController(
            EventRepository eventRepository,
            BookingRepository bookingRepository,
            RefundRequestRepository refundRequestRepository,
            FacultyRepository facultyRepository,
            UserRepository userRepository) {
        this.eventRepository = eventRepository;
        this.bookingRepository = bookingRepository;
        this.refundRequestRepository = refundRequestRepository;
        this.facultyRepository = facultyRepository;
        this.userRepository = userRepository;
    }

    private UUID getUserId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    @GetMapping("/events")
    public List<Event> getMyEvents(@AuthenticationPrincipal Jwt jwt) {
        return eventRepository.findByOrganizerId(getUserId(jwt));
    }

    @GetMapping("/faculties")
    public List<FacultyDto> getFaculties(@AuthenticationPrincipal Jwt jwt) {
        User u = userRepository.findById(getUserId(jwt)).orElseThrow();
        return facultyRepository.findByTenantId(u.getTenant().getId()).stream()
                .map(f -> new FacultyDto(f.getId(), f.getName()))
                .collect(Collectors.toList());
    }

    @GetMapping("/events/{id}/analytics")
    public ResponseEntity<?> getEventAnalytics(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        Event event = eventRepository.findById(id).orElse(null);
        if (event == null || !event.getOrganizer().getId().equals(getUserId(jwt))) {
            return ResponseEntity.notFound().build();
        }
        long bookings = bookingRepository.countConfirmedBookingsForEvent(id);
        Double revenue = bookingRepository.sumRevenueForEvent(id);
        return ResponseEntity.ok(Map.of(
            "bookings", bookings,
            "revenue", revenue != null ? revenue : 0.0,
            "capacity", event.getCapacity()
        ));
    }

    @GetMapping("/events/{id}/guests")
    public ResponseEntity<List<Booking>> getEventGuests(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        List<Booking> guests = bookingRepository.findByEventIdAndOrganizerId(id, getUserId(jwt));
        return ResponseEntity.ok(guests);
    }

    @PostMapping("/events/{id}/email")
    public ResponseEntity<?> sendEmailToAttendees(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @RequestBody Map<String, String> payload) {
        // Mock email sending
        return ResponseEntity.ok(Map.of("message", "Email sent to attendees successfully."));
    }

    @GetMapping("/bookings/recent")
    public List<Booking> getRecentBookings(@AuthenticationPrincipal Jwt jwt) {
        return bookingRepository.findRecentBookingsByOrganizer(getUserId(jwt), PageRequest.of(0, 10));
    }

    @GetMapping("/refunds/pending")
    public List<RefundRequest> getPendingRefunds(@AuthenticationPrincipal Jwt jwt) {
        return refundRequestRepository.findByOrganizerIdAndStatus(getUserId(jwt), "PENDING");
    }

    @PostMapping("/refunds/{id}/process")
    public ResponseEntity<?> processRefund(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        RefundRequest refund = refundRequestRepository.findById(id).orElse(null);
        if (refund == null || !refund.getBooking().getEvent().getOrganizer().getId().equals(getUserId(jwt))) {
            return ResponseEntity.notFound().build();
        }
        refund.setStatus("APPROVED");
        Booking b = refund.getBooking();
        b.setStatus("REFUNDED");
        bookingRepository.save(b);
        refundRequestRepository.save(refund);
        return ResponseEntity.ok(Map.of("message", "Refund processed successfully."));
    }

    @PostMapping("/refunds/{id}/decline")
    public ResponseEntity<?> declineRefund(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @RequestBody Map<String, String> payload) {
        RefundRequest refund = refundRequestRepository.findById(id).orElse(null);
        if (refund == null || !refund.getBooking().getEvent().getOrganizer().getId().equals(getUserId(jwt))) {
            return ResponseEntity.notFound().build();
        }
        refund.setStatus("DECLINED");
        refund.setDeclineReason(payload.get("reason"));
        refundRequestRepository.save(refund);
        return ResponseEntity.ok(Map.of("message", "Refund declined."));
    }
}
