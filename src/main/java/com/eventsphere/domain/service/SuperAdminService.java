package com.eventsphere.domain.service;

import com.eventsphere.domain.*;
import com.eventsphere.identity.dto.*;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class SuperAdminService {

    private static final Logger log = LoggerFactory.getLogger(SuperAdminService.class);

    private final TenantRepository tenantRepository;
    private final PayoutRepository payoutRepository;
    private final AnnouncementRepository announcementRepository;
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@eventsphere.app}")
    private String fromEmail;

    @Value("${eventsphere.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    public SuperAdminService(TenantRepository tenantRepository,
                             PayoutRepository payoutRepository,
                             AnnouncementRepository announcementRepository,
                             JavaMailSender mailSender) {
        this.tenantRepository = tenantRepository;
        this.payoutRepository = payoutRepository;
        this.announcementRepository = announcementRepository;
        this.mailSender = mailSender;
    }

    // ─── Tenants ─────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<Tenant> listAllTenants() {
        return tenantRepository.findAll();
    }

    @Transactional
    public Tenant onboardTenant(OnboardTenantRequest req) {
        Tenant tenant = new Tenant();
        tenant.setName(req.getUniversityName());
        tenant.setDomain(req.getDomain());
        tenant.setPrimaryColor(req.getPrimaryColor());
        tenant.setLogoUrl(req.getLogoUrl());
        tenant.setActive(true);
        Tenant saved = tenantRepository.save(tenant);

        // Send invitation email to the Tenant Admin
        try {
            sendTenantInviteEmail(req, saved.getId());
        } catch (Exception e) {
            log.error("Failed to send invitation email to {}: {}", req.getAdminEmail(), e.getMessage());
            // Do not fail the transaction — the tenant is created; email is best-effort
        }

        return saved;
    }

    private void sendTenantInviteEmail(OnboardTenantRequest req, UUID tenantId) throws MessagingException {
        MimeMessage msg = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
        helper.setFrom(fromEmail);
        helper.setTo(req.getAdminEmail());
        helper.setSubject("You've been invited to manage " + req.getUniversityName() + " on EventSphere");

        String encodedEmail = URLEncoder.encode(req.getAdminEmail(), StandardCharsets.UTF_8);
        String encodedName = URLEncoder.encode(req.getAdminFullName(), StandardCharsets.UTF_8);
        String inviteLink = frontendUrl + "/setup-admin?tenantId=" + tenantId + "&email=" + encodedEmail + "&name=" + encodedName;
        String html = """
                <div style="font-family: sans-serif; max-width: 600px; margin: auto; padding: 32px; background: #0f172a; color: #f8fafc; border-radius: 16px;">
                  <h1 style="font-size: 24px; font-weight: bold; margin-bottom: 8px;">Welcome to EventSphere! 🎉</h1>
                  <p style="color: #94a3b8;">Dear <strong style="color: #f8fafc;">%s</strong> (%s),</p>
                  <p style="color: #94a3b8;">You have been appointed as the Tenant Admin for <strong style="color: #f8fafc;">%s</strong> on the EventSphere platform.</p>
                  <p style="color: #94a3b8;">Click the button below to set your password and activate your account:</p>
                  <a href="%s" style="display: inline-block; margin: 24px 0; padding: 14px 28px; background: linear-gradient(135deg, #6366f1, #8b5cf6); color: #fff; border-radius: 10px; text-decoration: none; font-weight: bold;">Activate My Account</a>
                  <p style="color: #475569; font-size: 12px;">If you did not expect this invitation, you can ignore this email. The link expires in 7 days.</p>
                  <hr style="border-color: #1e293b; margin: 24px 0;">
                  <p style="color: #475569; font-size: 12px;">© 2026 EventSphere. All rights reserved.</p>
                </div>
                """.formatted(req.getAdminFullName(), req.getAdminDesignation(),
                req.getUniversityName(), inviteLink);

        helper.setText(html, true);
        mailSender.send(msg);
        log.info("Tenant invitation sent to {} for university {}", req.getAdminEmail(), req.getUniversityName());
    }

    // ─── Payouts ─────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<PayoutDto> listPayouts() {
        return payoutRepository.findAll().stream().map(PayoutDto::from).toList();
    }

    @Transactional
    public PayoutDto markPaid(UUID payoutId, MarkPaidRequest req) {
        Payout payout = payoutRepository.findById(payoutId)
                .orElseThrow(() -> new IllegalArgumentException("Payout not found: " + payoutId));

        if (payout.getStatus() == Payout.PayoutStatus.PAID) {
            throw new IllegalStateException("Payout " + payoutId + " is already marked as paid.");
        }

        payout.setStatus(Payout.PayoutStatus.PAID);
        payout.setTransactionRef(req.getTransactionRef());
        return PayoutDto.from(payoutRepository.save(payout));
    }

    // Seed initial payout data if table is empty (dev convenience)
    @Transactional
    public void seedPayoutsIfEmpty() {
        if (payoutRepository.count() > 0) return;

        Object[][] seed = {
                {"University of Moratuwa",  500000, 475000},
                {"University of Colombo",   200000, 190000},
                {"SLIIT",                   850000, 807500},
                {"University of Peradeniya",150000, 142500},
        };

        for (Object[] row : seed) {
            Payout p = new Payout();
            p.setTenantName((String) row[0]);
            p.setTotalSales(BigDecimal.valueOf((int) row[1]));
            p.setNetPayout(BigDecimal.valueOf((int) row[2]));
            p.setFeePercentage(5);
            p.setDate(LocalDate.now().minusDays((long)(Math.random() * 30)));
            payoutRepository.save(p);
        }
    }

    // ─── Announcements ───────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<Announcement> listAnnouncements() {
        return announcementRepository.findByActiveTrueOrderByCreatedAtDesc();
    }

    @Transactional
    public Announcement createAnnouncement(AnnouncementRequest req) {
        // Deactivate old announcements with same color to avoid stacking
        announcementRepository.findByActiveTrueOrderByCreatedAtDesc().stream()
                .filter(a -> a.getBannerColor().equals(req.getColor()))
                .forEach(a -> a.setActive(false));

        Announcement a = new Announcement();
        a.setMessage(req.getMessage());
        a.setBannerColor(req.getColor());
        a.setExpiryDate(req.getExpiryDate());
        return announcementRepository.save(a);
    }

    // ─── Email Campaigns ─────────────────────────────────────────────────────

    public void sendEmailCampaign(EmailCampaignRequest req) {
        log.info("Email campaign dispatched — role={} university={} subject='{}'",
                req.getTargetRole(), req.getTargetUniversity(), req.getSubject());

        try {
            // In production, fetch matching users from DB and loop.
            // For now, we send a campaign summary to the platform admin email.
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(fromEmail); // Sending campaign preview to admin
            helper.setSubject("[Campaign Preview] " + req.getSubject());

            String html = """
                    <div style="font-family: sans-serif; max-width: 600px; margin: auto; padding: 32px; background: #0f172a; color: #f8fafc; border-radius: 16px;">
                      <h1 style="font-size: 24px; font-weight: bold;">%s</h1>
                      <div style="color: #94a3b8; white-space: pre-wrap; margin-top: 16px;">%s</div>
                      <hr style="border-color: #1e293b; margin: 24px 0;">
                      <p style="color: #475569; font-size: 12px;">Target: %s @ %s</p>
                      <p style="color: #475569; font-size: 12px;">© 2026 EventSphere. All rights reserved.</p>
                    </div>
                    """.formatted(req.getSubject(), req.getBody(), req.getTargetRole(), req.getTargetUniversity());

            helper.setText(html, true);
            mailSender.send(msg);
        } catch (Exception e) {
            log.error("Campaign email failed: {}", e.getMessage());
            throw new RuntimeException("Failed to dispatch email campaign: " + e.getMessage(), e);
        }
    }
}
