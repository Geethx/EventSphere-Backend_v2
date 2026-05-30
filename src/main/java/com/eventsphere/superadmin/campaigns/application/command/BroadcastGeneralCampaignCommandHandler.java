package com.eventsphere.superadmin.campaigns.application.command;

import com.eventsphere.identity.entity.Role;
import com.eventsphere.identity.entity.User;
import com.eventsphere.identity.entity.UserStatus;
import com.eventsphere.identity.repository.UserRepository;
import com.eventsphere.notifications.event.BroadcastRequestedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BroadcastGeneralCampaignCommandHandler {

    private static final Logger log = LoggerFactory.getLogger(BroadcastGeneralCampaignCommandHandler.class);

    private final ApplicationEventPublisher eventPublisher;
    private final UserRepository userRepository;

    public BroadcastGeneralCampaignCommandHandler(ApplicationEventPublisher eventPublisher, UserRepository userRepository) {
        this.eventPublisher = eventPublisher;
        this.userRepository = userRepository;
    }

    public void handle(BroadcastGeneralCampaignCommand command) {
        log.info("Broadcasting General Campaign to Role: {}, University: {}", command.request().getTargetRole(), command.request().getTargetUniversity());

        try {
            List<User> targetUsers = fetchTargetUsers(command.request().getTargetRole(), command.request().getTargetUniversity());
            
            String html = generateGeneralHtml(command);

            Set<String> recipientEmails = targetUsers.stream()
                    .map(User::getEmail)
                    .collect(Collectors.toSet());

            eventPublisher.publishEvent(new BroadcastRequestedEvent(recipientEmails, command.request().getSubject(), html));

            log.info("Published general campaign event for {} users", targetUsers.size());
        } catch (Exception e) {
            log.error("Broadcast failed: {}", e.getMessage());
            throw new RuntimeException("Failed to dispatch general campaign broadcast", e);
        }
    }

    private List<User> fetchTargetUsers(String roleString, String universityId) {
        Role targetRole = parseRole(roleString);
        if (targetRole != null && universityId != null && !universityId.equals("All Universities")) {
            return userRepository.findByTenantIdAndRoleAndStatus(UUID.fromString(universityId), targetRole, UserStatus.ACTIVE);
        } else if (targetRole != null) {
            return userRepository.findByRoleAndStatus(targetRole, UserStatus.ACTIVE);
        } else if (universityId != null && !universityId.equals("All Universities")) {
            return userRepository.findByTenantIdAndStatus(UUID.fromString(universityId), UserStatus.ACTIVE);
        } else {
            return userRepository.findByStatus(UserStatus.ACTIVE);
        }
    }

    private Role parseRole(String roleString) {
        if ("Attendees".equals(roleString)) return Role.ATTENDEE;
        if ("Organizers".equals(roleString)) return Role.ORGANIZER;
        if ("Tenant Admins".equals(roleString)) return Role.TENANT_ADMIN;
        return null;
    }

    private String generateGeneralHtml(BroadcastGeneralCampaignCommand command) {
        return """
                <!DOCTYPE html>
                <html>
                <body style="margin:0;padding:0;font-family:'Inter',sans-serif;background-color:#f1f5f9;">
                  <table width="100%%" cellpadding="0" cellspacing="0" style="background-color:#f1f5f9;padding:40px 20px;">
                    <tr>
                      <td align="center">
                        <table width="600" cellpadding="0" cellspacing="0" style="background-color:#ffffff;border-radius:16px;overflow:hidden;box-shadow:0 10px 25px -5px rgba(0,0,0,0.05);">
                          <tr>
                            <td style="background:linear-gradient(135deg, #1e3a8a 0%%, #4f46e5 100%%);padding:32px 40px;text-align:center;">
                              <h2 style="color:#ffffff;font-size:28px;font-weight:800;margin:0;letter-spacing:-0.5px;">EventSphere</h2>
                            </td>
                          </tr>
                          <tr>
                            <td style="padding:40px;">
                              <h1 style="color:#0f172a;font-size:24px;font-weight:700;margin-top:0;margin-bottom:24px;">%s</h1>
                              <div style="color:#475569;font-size:16px;line-height:1.7;">
                                  %s
                              </div>
                            </td>
                          </tr>
                          <tr>
                            <td style="background-color:#f8fafc;padding:24px 40px;text-align:center;border-top:1px solid #e2e8f0;">
                              <p style="color:#64748b;font-size:13px;margin:0;">You're receiving this because you are registered on EventSphere.</p>
                              <p style="color:#94a3b8;font-size:12px;margin:8px 0 0 0;">&copy; 2026 EventSphere. All rights reserved.</p>
                            </td>
                          </tr>
                        </table>
                      </td>
                    </tr>
                  </table>
                </body>
                </html>
                """.formatted(command.request().getSubject(), command.request().getBody().replace("\n", "<br/>"));
    }
}
