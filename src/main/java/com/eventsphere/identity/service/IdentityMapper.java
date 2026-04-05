package com.eventsphere.identity.service;

import com.eventsphere.identity.dto.AttendeeProfileDto;
import com.eventsphere.identity.dto.OrganizerProfileDto;
import com.eventsphere.identity.dto.UserResponseDto;
import com.eventsphere.identity.entity.AttendeeProfile;
import com.eventsphere.identity.entity.OrganizerProfile;
import com.eventsphere.identity.entity.User;

final class IdentityMapper {

    private IdentityMapper() {}

    static UserResponseDto toResponse(User user) {
        return new UserResponseDto(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                user.getRole(),
                user.getTenant() != null ? user.getTenant().getId() : null,
                user.getInvitedBy(),
                user.getStatus(),
                toAttendeeDto(user.getAttendeeProfile()),
                toOrganizerDto(user.getOrganizerProfile()));
    }

    private static AttendeeProfileDto toAttendeeDto(AttendeeProfile profile) {
        if (profile == null) {
            return null;
        }
        return new AttendeeProfileDto(
                profile.getAddress(),
                profile.isStudent(),
                profile.getFaculty(),
                profile.getBatchYear(),
                profile.getUniversityEmail(),
                profile.getIdCardUrl());
    }

    private static OrganizerProfileDto toOrganizerDto(OrganizerProfile profile) {
        if (profile == null) {
            return null;
        }
        return new OrganizerProfileDto(
                profile.getClubName(), profile.getDescription(), profile.getApprovalDocumentUrl());
    }
}
