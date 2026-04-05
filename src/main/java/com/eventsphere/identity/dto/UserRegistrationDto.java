package com.eventsphere.identity.dto;

import com.eventsphere.identity.entity.Role;
import com.eventsphere.identity.entity.UserStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Registration payload after Supabase Auth. Supports either nested {@code attendeeProfile} /
 * {@code organizerProfile} objects or the same fields flattened at the root (for simpler SPA forms).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserRegistrationDto {

    @NotNull private UUID id;

    @NotBlank
    @Email
    private String email;

    private String fullName;
    private String phone;

    @NotNull private Role role;

    /** Required for tenant-scoped roles except outside attendees (see service rules). */
    private UUID tenantId;

    /** Set by the system for invitations; ignored or validated on self-service signup. */
    private UUID invitedBy;

    /**
     * Optional hint from the client; the service enforces ORGANIZER = {@link UserStatus#PENDING} on first signup and
     * invite completion rules for {@link UserStatus#ACTIVE}.
     */
    private UserStatus status;

    private AttendeeProfileDto attendeeProfile;
    private OrganizerProfileDto organizerProfile;

    // --- Flat attendee fields (used when attendeeProfile is omitted) ---
    private String address;

    @JsonProperty("isStudent")
    private Boolean student;

    private String faculty;
    private Integer batchYear;
    private String universityEmail;
    private String idCardUrl;

    // --- Flat organizer fields (used when organizerProfile is omitted) ---
    private String clubName;
    private String description;
    private String approvalDocumentUrl;

    public AttendeeProfileDto resolvedAttendeeProfile() {
        if (attendeeProfile != null) {
            return attendeeProfile;
        }
        if (!hasFlatAttendeeInput()) {
            return null;
        }
        boolean isStudent = Boolean.TRUE.equals(student);
        return new AttendeeProfileDto(
                address, isStudent, faculty, batchYear, universityEmail, idCardUrl);
    }

    public OrganizerProfileDto resolvedOrganizerProfile() {
        if (organizerProfile != null) {
            return organizerProfile;
        }
        if (clubName == null && description == null && approvalDocumentUrl == null) {
            return null;
        }
        return new OrganizerProfileDto(clubName, description, approvalDocumentUrl);
    }

    private boolean hasFlatAttendeeInput() {
        return address != null
                || student != null
                || faculty != null
                || batchYear != null
                || universityEmail != null
                || idCardUrl != null;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public void setTenantId(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public UUID getInvitedBy() {
        return invitedBy;
    }

    public void setInvitedBy(UUID invitedBy) {
        this.invitedBy = invitedBy;
    }

    public UserStatus getStatus() {
        return status;
    }

    public void setStatus(UserStatus status) {
        this.status = status;
    }

    public AttendeeProfileDto getAttendeeProfile() {
        return attendeeProfile;
    }

    public void setAttendeeProfile(AttendeeProfileDto attendeeProfile) {
        this.attendeeProfile = attendeeProfile;
    }

    public OrganizerProfileDto getOrganizerProfile() {
        return organizerProfile;
    }

    public void setOrganizerProfile(OrganizerProfileDto organizerProfile) {
        this.organizerProfile = organizerProfile;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Boolean getStudent() {
        return student;
    }

    public void setStudent(Boolean student) {
        this.student = student;
    }

    public String getFaculty() {
        return faculty;
    }

    public void setFaculty(String faculty) {
        this.faculty = faculty;
    }

    public Integer getBatchYear() {
        return batchYear;
    }

    public void setBatchYear(Integer batchYear) {
        this.batchYear = batchYear;
    }

    public String getUniversityEmail() {
        return universityEmail;
    }

    public void setUniversityEmail(String universityEmail) {
        this.universityEmail = universityEmail;
    }

    public String getIdCardUrl() {
        return idCardUrl;
    }

    public void setIdCardUrl(String idCardUrl) {
        this.idCardUrl = idCardUrl;
    }

    public String getClubName() {
        return clubName;
    }

    public void setClubName(String clubName) {
        this.clubName = clubName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getApprovalDocumentUrl() {
        return approvalDocumentUrl;
    }

    public void setApprovalDocumentUrl(String approvalDocumentUrl) {
        this.approvalDocumentUrl = approvalDocumentUrl;
    }
}
