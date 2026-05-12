package com.eventsphere.organizer.ticketing.service;

import com.eventsphere.integration.email.EmailService;
import com.eventsphere.integration.qrcode.QRCodeGenerator;
import com.eventsphere.integration.stripe.StripeRefundService;
import com.eventsphere.organizer.events.entity.Event;
import com.eventsphere.organizer.events.repository.EventRepository;
import com.eventsphere.organizer.ticketing.dto.*;
import com.eventsphere.organizer.ticketing.entity.Attendee;
import com.eventsphere.organizer.ticketing.entity.Booking;
import com.eventsphere.organizer.ticketing.entity.PromoCode;
import com.eventsphere.organizer.ticketing.entity.TicketTier;
import com.eventsphere.organizer.ticketing.repository.AttendeeRepository;
import com.eventsphere.organizer.ticketing.repository.BookingRepository;
import com.eventsphere.organizer.ticketing.repository.PromoCodeRepository;
import com.eventsphere.organizer.ticketing.repository.TicketTierRepository;
import com.stripe.model.Refund;
import jakarta.mail.MessagingException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class BookingCommandService {

    private final BookingRepository bookingRepository;
    private final AttendeeRepository attendeeRepository;
    private final EventRepository eventRepository;
    private final TicketTierRepository ticketTierRepository;
    private final PromoCodeRepository promoCodeRepository;
    private final QRCodeGenerator qrCodeGenerator;
    private final EmailService emailService;
    private final StripeRefundService stripeRefundService;

    public BookingCommandService(BookingRepository bookingRepository,
                                 AttendeeRepository attendeeRepository,
                                 EventRepository eventRepository,
                                 TicketTierRepository ticketTierRepository,
                                 PromoCodeRepository promoCodeRepository,
                                 QRCodeGenerator qrCodeGenerator,
                                 EmailService emailService,
                                 StripeRefundService stripeRefundService) {
        this.bookingRepository = bookingRepository;
        this.attendeeRepository = attendeeRepository;
        this.eventRepository = eventRepository;
        this.ticketTierRepository = ticketTierRepository;
        this.promoCodeRepository = promoCodeRepository;
        this.qrCodeGenerator = qrCodeGenerator;
        this.emailService = emailService;
        this.stripeRefundService = stripeRefundService;
    }

    // ─── Create Booking ────────────────────────────────────────────────────────

    /**
     * Creates a confirmed booking after the frontend completes Stripe Checkout.
     * <ol>
     *   <li>Applies promo code (if provided) and calculates the final total.</li>
     *   <li>Creates the {@link Booking} record.</li>
     *   <li>Creates each {@link Attendee} record.</li>
     * </ol>
     * QR code generation is deferred until generate-receipt is called.
     */
    public BookingResponse createBooking(CreateBookingRequest request) {
        Event event = eventRepository.findById(request.eventId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Event not found: " + request.eventId()));

        // Calculate total from ticket tiers
        BigDecimal total = BigDecimal.ZERO;
        List<TicketTier> tiers = new ArrayList<>();
        for (AttendeeInput ai : request.attendees()) {
            TicketTier tier = ticketTierRepository.findById(ai.ticketTierId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Ticket tier not found: " + ai.ticketTierId()));
            if (!tier.getEvent().getId().equals(event.getId())) {
                throw new IllegalArgumentException(
                        "Ticket tier " + ai.ticketTierId() + " does not belong to this event");
            }
            total = total.add(tier.getPrice());
            tiers.add(tier);
        }

        // Apply promo code if present
        PromoCode appliedPromo = null;
        if (request.promoCode() != null && !request.promoCode().isBlank()) {
            PromoCode promo = promoCodeRepository.findByCode(request.promoCode().toUpperCase())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Promo code not found: " + request.promoCode()));

            if (!promo.getEvent().getId().equals(event.getId())) {
                throw new IllegalArgumentException("Promo code is not valid for this event");
            }

            if (promo.getMaxUses() != null && promo.getUsesCount() >= promo.getMaxUses()) {
                throw new IllegalArgumentException("Promo code usage limit has been reached");
            }

            total = PromoCodeCommandService.calculateDiscounted(total, promo);

            // Increment uses_count
            promo.setUsesCount(promo.getUsesCount() + 1);
            promoCodeRepository.save(promo);
            appliedPromo = promo;
        }

        // Persist booking
        Booking booking = new Booking();
        booking.setEvent(event);
        booking.setPurchaserEmail(request.purchaserEmail());
        booking.setPurchaserId(request.purchaserId());
        booking.setTotalAmount(total);
        booking.setStatus("CONFIRMED");
        booking.setStripePaymentIntentId(request.stripePaymentIntentId());
        Booking savedBooking = bookingRepository.save(booking);

        // Persist attendees
        for (int i = 0; i < request.attendees().size(); i++) {
            AttendeeInput ai = request.attendees().get(i);
            Attendee attendee = new Attendee();
            attendee.setBooking(savedBooking);
            attendee.setTicketTier(tiers.get(i));
            attendee.setAttendeeName(ai.attendeeName());
            attendee.setAttendeeEmail(ai.attendeeEmail());
            attendee.setCheckInStatus(false);
            attendeeRepository.save(attendee);
        }

        return BookingResponse.from(savedBooking);
    }

    // ─── Generate Receipt Preview ──────────────────────────────────────────────

    /**
     * Generates the receipt preview and QR codes for all attendees.
     * Does NOT send any email. Returns data for manual review on the Organizer frontend.
     */
    public ReceiptPreviewResponse generateReceiptPreview(UUID bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));

        List<Attendee> attendees = attendeeRepository.findByBookingId(bookingId);

        // Generate QR Codes for attendees that don't have one yet
        for (Attendee attendee : attendees) {
            if (attendee.getQrCodeUrl() == null || attendee.getQrCodeUrl().isEmpty()) {
                try {
                    String qrData = "TICKET:" + attendee.getId()
                            + "|EVENT:" + booking.getEvent().getId()
                            + "|TIER:" + attendee.getTicketTier().getId();
                    String base64Qr = qrCodeGenerator.generateQRCodeBase64(qrData);
                    attendee.setQrCodeUrl(base64Qr);
                } catch (Exception e) {
                    throw new RuntimeException(
                            "Failed to generate QR Code for attendee " + attendee.getId(), e);
                }
            }
        }
        attendeeRepository.saveAll(attendees);

        List<AttendeeResponse> attendeeResponses = attendees.stream()
                .map(AttendeeResponse::from)
                .toList();

        String htmlBody = buildReceiptHtml(booking, attendees);

        return new ReceiptPreviewResponse(
                BookingResponse.from(booking),
                attendeeResponses,
                "Your Ticket Receipt for " + booking.getEvent().getTitle(),
                htmlBody
        );
    }

    // ─── Dispatch Receipt ──────────────────────────────────────────────────────

    /**
     * Final step: Organizer calls this to dispatch the receipt to the attendee.
     * Accepts an optional custom HTML body and optional manual file attachments.
     */
    public void dispatchReceipt(UUID bookingId, String customHtmlBody,
                                MultipartFile[] optionalAttachments) throws MessagingException {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));

        String subject = "Your Tickets for " + booking.getEvent().getTitle();
        emailService.sendHtmlEmailWithAttachments(
                booking.getPurchaserEmail(), subject, customHtmlBody, optionalAttachments);

        booking.setStatus("RECEIPT_DISPATCHED");
        bookingRepository.save(booking);
    }

    // ─── Stripe Refund ─────────────────────────────────────────────────────────

    /**
     * Issues a percentage-based Stripe refund against the booking's payment intent.
     * Updates booking status to REFUNDED upon success.
     */
    public Refund issueRefund(UUID bookingId, double refundPercentage) throws Exception {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));

        if (booking.getStripePaymentIntentId() == null
                || booking.getStripePaymentIntentId().isBlank()) {
            throw new IllegalArgumentException(
                    "This booking has no Stripe Payment Intent on record — cannot refund");
        }

        if ("REFUNDED".equals(booking.getStatus())) {
            throw new IllegalStateException("This booking has already been refunded");
        }

        Refund refund = stripeRefundService.refundPayment(
                booking.getStripePaymentIntentId(), refundPercentage);

        booking.setStatus("REFUNDED");
        bookingRepository.save(booking);

        return refund;
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private static String buildReceiptHtml(Booking booking, List<Attendee> attendees) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div style='font-family:sans-serif;max-width:600px;margin:0 auto;'>")
          .append("<h1 style='color:#1a1a2e;'>🎟 Booking Confirmation</h1>")
          .append("<p><strong>Event:</strong> ").append(booking.getEvent().getTitle()).append("</p>")
          .append("<p><strong>Total Amount Paid:</strong> $").append(booking.getTotalAmount()).append("</p>")
          .append("<p><strong>Status:</strong> ").append(booking.getStatus()).append("</p>")
          .append("<hr/><h2>Your Tickets</h2>");

        for (Attendee a : attendees) {
            sb.append("<div style='border:1px solid #eee;padding:16px;margin:8px 0;border-radius:8px;'>")
              .append("<p><strong>").append(a.getAttendeeName()).append("</strong></p>")
              .append("<p>Tier: ").append(a.getTicketTier().getName()).append("</p>");
            if (a.getQrCodeUrl() != null) {
                sb.append("<img src='").append(a.getQrCodeUrl())
                  .append("' alt='QR Code' width='200' height='200'/>");
            }
            sb.append("</div>");
        }

        sb.append("<hr/><p style='color:#888;font-size:0.85em;'>")
          .append("This is an automated receipt from EventSphere. Please do not reply.</p>")
          .append("</div>");
        return sb.toString();
    }
}
