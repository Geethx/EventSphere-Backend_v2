package com.eventsphere.notifications.event;

import org.springframework.web.multipart.MultipartFile;

public record ReceiptDispatchedEvent(
        String purchaserEmail,
        String subject,
        String htmlBody,
        MultipartFile[] attachments
) {
}
