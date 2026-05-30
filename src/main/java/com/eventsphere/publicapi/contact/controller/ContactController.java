package com.eventsphere.publicapi.contact.controller;

import com.eventsphere.publicapi.contact.dto.ContactRequest;
import com.eventsphere.publicapi.contact.service.ContactCommandService;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Public endpoint for the "Contact Us" form submission.
 * No authentication required.
 */
@RestController
@RequestMapping("/api/public/contact")
public class ContactController {

    private final ContactCommandService contactCommandService;

    public ContactController(ContactCommandService contactCommandService) {
        this.contactCommandService = contactCommandService;
    }

    /**
     * POST /api/public/contact
     * Accepts a validated contact form and dispatches it as an HTML email to the Super Admin.
     */
    @PostMapping
    public ResponseEntity<Map<String, String>> submitContactForm(
            @Valid @RequestBody ContactRequest request) throws MessagingException {

        contactCommandService.submitContactForm(request);

        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Thank you for contacting us! We will get back to you shortly."
        ));
    }

    /**
     * POST /api/public/contact/partnership
     * Accepts a partnership form and stores it in the database.
     */
    @PostMapping("/partnership")
    public ResponseEntity<Map<String, String>> submitPartnershipForm(
            @Valid @RequestBody com.eventsphere.publicapi.contact.dto.PartnershipSubmissionRequest request) throws MessagingException {

        contactCommandService.submitPartnershipRequest(request);

        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Partnership request submitted successfully! We will review your application and contact you soon."
        ));
    }
}
