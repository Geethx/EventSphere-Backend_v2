package com.eventsphere.superadmin.campaigns.application.query;

import com.eventsphere.identity.entity.Role;
import com.eventsphere.identity.entity.UserStatus;
import com.eventsphere.identity.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class GetGeneralCampaignReachQueryHandler {

    private final UserRepository userRepository;

    public GetGeneralCampaignReachQueryHandler(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public long handle(String roleString, String universityId) {
        Role targetRole = parseRole(roleString);
        
        if (targetRole != null && universityId != null && !universityId.equals("All Universities")) {
            return userRepository.countByTenantIdAndRoleAndStatus(UUID.fromString(universityId), targetRole, UserStatus.ACTIVE);
        } else if (targetRole != null) {
            return userRepository.countByRoleAndStatus(targetRole, UserStatus.ACTIVE);
        } else if (universityId != null && !universityId.equals("All Universities")) {
            return userRepository.countByTenantIdAndStatus(UUID.fromString(universityId), UserStatus.ACTIVE);
        } else {
            return userRepository.countByStatus(UserStatus.ACTIVE);
        }
    }

    private Role parseRole(String roleString) {
        if ("Attendees".equals(roleString)) return Role.ATTENDEE;
        if ("Organizers".equals(roleString)) return Role.ORGANIZER;
        if ("Tenant Admins".equals(roleString)) return Role.TENANT_ADMIN;
        return null;
    }
}
