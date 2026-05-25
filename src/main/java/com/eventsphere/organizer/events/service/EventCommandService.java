package com.eventsphere.organizer.events.service;

import com.eventsphere.integration.cloudinary.CloudinaryService;
import com.eventsphere.integration.email.EmailService;
import com.eventsphere.organizer.events.dto.EventResponse;
import com.eventsphere.organizer.events.entity.Event;
import com.eventsphere.organizer.events.entity.EventStatus;
import com.eventsphere.organizer.events.repository.EventRepository;
import com.eventsphere.organizer.team.entity.Organizer;
import com.eventsphere.organizer.team.repository.OrganizerRepository;
import com.eventsphere.organizer.ticketing.entity.Attendee;
import com.eventsphere.organizer.ticketing.repository.AttendeeRepository;
import jakarta.mail.MessagingException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class EventCommandService {

    private final EventRepository eventRepository;
    private final OrganizerRepository organizerRepository;
    private final AttendeeRepository attendeeRepository;
    private final EmailService emailService;
    private final CloudinaryService cloudinaryService;

    public EventCommandService(EventRepository eventRepository,
                               OrganizerRepository organizerRepository,
                               AttendeeRepository attendeeRepository,
                               EmailService emailService,
                               CloudinaryService cloudinaryService) {
        this.eventRepository = eventRepository;
        this.organizerRepository = organizerRepository;
        this.attendeeRepository = attendeeRepository;
        this.emailService = emailService;
        this.cloudinaryService = cloudinaryService;
    }

    // ─── Create ───────────────────────────────────────────────────────────────

    /**
     * Creates a new event for the given organizer.
     * If a cover image is provided, it is uploaded to Cloudinary and only the
     * secure URL is persisted — binary data is never stored in the database.
     */
    public EventResponse createEvent(UUID organizerId,
                                     String title,
                                     String description,
                                     LocalDateTime eventDate,
                                     String location,
                                     Integer totalCapacity,
                                     MultipartFile coverImage) throws IOException {
        Organizer organizer = organizerRepository.findById(organizerId)
                .orElseThrow(() -> new IllegalArgumentException("Organizer not found: " + organizerId));

        String coverImageUrl = null;
        if (coverImage != null && !coverImage.isEmpty()) {
            coverImageUrl = cloudinaryService.uploadFile(coverImage);
        }

        Event event = new Event();
        event.setOrganizer(organizer);
        event.setTitle(title);
        event.setDescription(description);
        event.setEventDate(eventDate);
        event.setLocation(location);
        event.setTotalCapacity(totalCapacity);
        event.setCoverImageUrl(coverImageUrl);
        event.setTenantId(organizer.getTenantId());
        event.setStatus(EventStatus.PENDING_APPROVAL);

        return EventResponse.from(eventRepository.save(event));
    }

    // ─── Update ───────────────────────────────────────────────────────────────

    /**
     * Updates mutable fields of an event. Ownership verified via organizerId.
     * Pass null for coverImage to leave the existing image unchanged.
     */
    public EventResponse updateEvent(UUID eventId,
                                     UUID organizerId,
                                     String title,
                                     String description,
                                     LocalDateTime eventDate,
                                     String location,
                                     Integer totalCapacity,
                                     MultipartFile coverImage) throws IOException {
        Event event = eventRepository.findByIdAndOrganizerId(eventId, organizerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Event not found or does not belong to this organizer: " + eventId));

        if (title != null && !title.isBlank()) event.setTitle(title);
        if (description != null) event.setDescription(description);
        if (eventDate != null) event.setEventDate(eventDate);
        if (location != null) event.setLocation(location);
        if (totalCapacity != null) event.setTotalCapacity(totalCapacity);

        if (coverImage != null && !coverImage.isEmpty()) {
            String newUrl = cloudinaryService.uploadFile(coverImage);
            event.setCoverImageUrl(newUrl);
        }

        return EventResponse.from(eventRepository.save(event));
    }

    // ─── Soft Delete ──────────────────────────────────────────────────────────

    /**
     * Soft-deletes an event (sets deleted_at via @SQLDelete).
     * Ownership verified via organizerId.
     */
    public void deleteEvent(UUID eventId, UUID organizerId) {
        Event event = eventRepository.findByIdAndOrganizerId(eventId, organizerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Event not found or does not belong to this organizer: " + eventId));
        eventRepository.delete(event); // triggers @SQLDelete
    }

    // ─── Postpone ─────────────────────────────────────────────────────────────

    /**
     * Postpones the event to a new date and immediately dispatches
     * HTML notification emails to all registered attendees.
     */
    public EventResponse postponeEvent(UUID eventId, UUID organizerId, LocalDateTime newDate) {
        Event event = eventRepository.findByIdAndOrganizerId(eventId, organizerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Event not found or does not belong to this organizer: " + eventId));

        event.setEventDate(newDate);
        Event updatedEvent = eventRepository.save(event);

        // Notify all attendees linked to this event
        List<Attendee> attendees = attendeeRepository.findByBookingEventId(eventId);
        String formattedDate = newDate.format(
                DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy 'at' h:mm a"));

        for (Attendee attendee : attendees) {
            String subject = "Important Update: " + event.getTitle() + " has been postponed";
            String body = "<h1 style='color:#1a1a2e;'>Event Postponement Notice</h1>"
                    + "<p>Dear <strong>" + attendee.getAttendeeName() + "</strong>,</p>"
                    + "<p>We are writing to inform you that <strong>" + event.getTitle()
                    + "</strong> has been rescheduled to:</p>"
                    + "<p style='font-size:1.1em;'><strong>📅 New Date/Time:</strong> "
                    + formattedDate + "</p>"
                    + "<p>Your current tickets remain valid for the new date. "
                    + "If you have any concerns, please reply to this email.</p>"
                    + "<p>We apologise for any inconvenience.</p>"
                    + "<p>— The EventSphere Team</p>";
            try {
                emailService.sendHtmlEmail(attendee.getAttendeeEmail(), subject, body);
            } catch (MessagingException e) {
                // Log and continue — do not fail the postpone operation for email issues
                System.err.println("Failed to send postponement email to: "
                        + attendee.getAttendeeEmail() + " | " + e.getMessage());
            }
        }

        return EventResponse.from(updatedEvent);
    }
}
