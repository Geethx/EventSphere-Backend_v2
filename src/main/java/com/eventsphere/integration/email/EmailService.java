package com.eventsphere.integration.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.UnsupportedEncodingException;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamSource;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Async
    public void sendHtmlEmail(String to, String subject, String htmlBody) throws MessagingException {
        sendHtmlEmailWithAttachments(to, subject, htmlBody, null);
    }

    @Async
    public void sendHtmlEmailWithAttachments(String to, String subject, String htmlBody, MultipartFile[] attachments) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlBody, true);
        try {
            helper.setFrom("sajeewakaralliyadda@gmail.com", "EventSphere");
        } catch (UnsupportedEncodingException e) {
            throw new MessagingException("Sender name encoding failed", e);
        }

        if (attachments != null) {
            for (MultipartFile file : attachments) {
                if (!file.isEmpty()) {
                    helper.addAttachment(file.getOriginalFilename(), file);
                }
            }
        }

        mailSender.send(message);
    }

    @Async
    public void sendTicketConfirmationEmail(
            String to,
            String eventName,
            String date,
            String time,
            String venue,
            String bookingRef,
            byte[] qrCodeImage) throws MessagingException {

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(to);
        helper.setSubject("Your Ticket Confirmation - " + eventName);

        try {
            helper.setFrom("sajeewakaralliyadda@gmail.com", "EventSphere");
        } catch (UnsupportedEncodingException e) {
            throw new MessagingException("Sender name encoding failed", e);
        }

        String htmlBody = "<!DOCTYPE html><html>"
                + "<body style=\"margin:0;padding:0;font-family:'Inter',sans-serif;background-color:#f1f5f9;\">"
                + "<table width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"background-color:#f1f5f9;padding:40px 20px;\">"
                + "<tr><td align=\"center\">"
                + "<table width=\"600\" cellpadding=\"0\" cellspacing=\"0\" style=\"background-color:#ffffff;border-radius:16px;overflow:hidden;box-shadow:0 10px 25px -5px rgba(0,0,0,0.05);\">"
                + "<tr><td style=\"background:linear-gradient(135deg, #1e3a8a 0%, #4f46e5 100%);padding:40px;text-align:center;\">"
                + "<h2 style=\"color:#ffffff;font-size:32px;font-weight:800;margin:0;letter-spacing:-1px;\">EventSphere</h2>"
                + "</td></tr>"
                + "<tr><td style=\"padding:40px;\">"
                + "<h1 style=\"color:#0f172a;font-size:24px;font-weight:700;margin-top:0;margin-bottom:24px;\">🎟 Your Ticket is Confirmed!</h1>"
                + "<p style=\"color:#334155;font-size:16px;line-height:1.6;margin-top:0;\">Get ready for an amazing experience. Here are your event details:</p>"
                
                + "<div style=\"background-color:#f8fafc;padding:24px;border-radius:12px;margin:32px 0;border:1px solid #e2e8f0;\">"
                + "<p style=\"margin:0 0 12px 0;color:#334155;font-size:16px;\"><strong>Event:</strong> " + eventName + "</p>"
                + "<p style=\"margin:0 0 12px 0;color:#334155;font-size:16px;\"><strong>Date:</strong> " + date + "</p>"
                + "<p style=\"margin:0 0 12px 0;color:#334155;font-size:16px;\"><strong>Time:</strong> " + time + "</p>"
                + "<p style=\"margin:0 0 12px 0;color:#334155;font-size:16px;\"><strong>Venue:</strong> " + venue + "</p>"
                + "<p style=\"margin:0;color:#334155;font-size:16px;\"><strong>Booking Ref:</strong> <span style=\"color:#059669;font-weight:600;\">" + bookingRef + "</span></p>"
                + "</div>"
                
                + "<div style=\"text-align:center;margin:32px 0;\">"
                + "<h3 style=\"color:#0f172a;font-size:18px;font-weight:600;margin-top:0;margin-bottom:16px;\">Your Entry Ticket</h3>"
                + "<div style=\"display:inline-block;padding:16px;background-color:#ffffff;border-radius:12px;border:2px dashed #cbd5e1;\">"
                + "<img src=\"cid:qrCodeImage\" alt=\"Ticket QR Code\" width=\"250\" height=\"250\" style=\"display:block;margin:0 auto;\"/>"
                + "</div>"
                + "<p style=\"color:#64748b;font-size:14px;margin-top:16px;\">Please present this QR code at the entrance.</p>"
                + "</div>"
                
                + "<p style=\"color:#64748b;font-size:15px;line-height:1.6;margin-bottom:0;\">If you have any questions, feel free to reply to this email.</p>"
                + "</td></tr>"
                + "<tr><td style=\"background-color:#f8fafc;padding:24px 40px;text-align:center;border-top:1px solid #e2e8f0;\">"
                + "<p style=\"color:#94a3b8;font-size:12px;margin:0;\">&copy; 2026 EventSphere. All rights reserved.</p>"
                + "</td></tr>"
                + "</table>"
                + "</td></tr>"
                + "</table>"
                + "</body></html>";

        helper.setText(htmlBody, true);
        
        if (qrCodeImage != null && qrCodeImage.length > 0) {
            InputStreamSource qrSource = new ByteArrayResource(qrCodeImage);
            helper.addInline("qrCodeImage", qrSource, "image/png");
        }

        mailSender.send(message);
    }
}
