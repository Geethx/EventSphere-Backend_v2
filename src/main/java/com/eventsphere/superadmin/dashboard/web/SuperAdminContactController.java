package com.eventsphere.superadmin.dashboard.web;

import com.eventsphere.publicapi.contact.repository.ContactMessageRepository;
import com.eventsphere.superadmin.dashboard.dto.ContactMessageDto;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/superadmin/contact-messages")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class SuperAdminContactController {

    private final ContactMessageRepository contactMessageRepository;

    public SuperAdminContactController(ContactMessageRepository contactMessageRepository) {
        this.contactMessageRepository = contactMessageRepository;
    }

    @GetMapping
    public ResponseEntity<List<ContactMessageDto>> getContactMessages() {
        List<ContactMessageDto> messages = contactMessageRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(m -> new ContactMessageDto(
                        m.getId(),
                        m.getFirstName(),
                        m.getLastName(),
                        m.getEmail(),
                        m.getSubject(),
                        m.getMessage(),
                        m.getStatus(),
                        m.getCreatedAt(),
                        m.getUpdatedAt()
                ))
                .toList();
        return ResponseEntity.ok(messages);
    }
}
