package com.eventsphere.attendee.registration.service;

import com.eventsphere.attendee.registration.dto.RegistrationRequest;
import com.eventsphere.attendee.registration.dto.RegistrationResponse;
import com.eventsphere.identity.entity.Tenant;
import com.eventsphere.identity.repository.TenantRepository;
import com.eventsphere.identity.entity.AttendeeProfile;
import com.eventsphere.identity.entity.User;
import com.eventsphere.identity.repository.AttendeeProfileRepository;
import com.eventsphere.identity.repository.UserRepository;
import com.eventsphere.integration.cloudinary.CloudinaryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

/**
 * Handles the two-tier attendee registration flow.
 * <ol>
 *   <li><b>Outside Attendee</b> — minimal profile, no domain validation.</li>
 *   <li><b>University Student</b> — email validated against tenant domain,
 *       University ID photo uploaded to Cloudinary.</li>
 * </ol>
 */
@Service
@Transactional
public class RegistrationCommandService {

    private final UserRepository userRepository;
    private final AttendeeProfileRepository profileRepository;
    private final TenantRepository tenantRepository;
    private final CloudinaryService cloudinaryService;

    public RegistrationCommandService(UserRepository userRepository,
                                      AttendeeProfileRepository profileRepository,
                                      TenantRepository tenantRepository,
                                      CloudinaryService cloudinaryService) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.tenantRepository = tenantRepository;
        this.cloudinaryService = cloudinaryService;
    }

    /**
     * Completes the attendee profile. Idempotent — updates the profile if it already exists.
     *
     * @param userId  the Supabase UID (from JWT {@code sub} claim)
     * @param request the registration form data
     * @param idCard  optional; required only when {@code request.student() == true}
     */
    public RegistrationResponse completeProfile(UUID userId,
                                                RegistrationRequest request,
                                                MultipartFile idCard) throws IOException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        AttendeeProfile profile = profileRepository.findByUserId(userId)
                .orElseGet(() -> {
                    AttendeeProfile p = new AttendeeProfile();
                    p.setUser(user);
                    return p;
                });

        profile.setAddress(request.address());
        profile.setStudent(request.student());

        if (request.student()) {
            // ── University Student Path ──────────────────────────────────────

            if (request.tenantId() == null) {
                throw new IllegalArgumentException("tenantId is required for university students");
            }
            if (request.universityEmail() == null || request.universityEmail().isBlank()) {
                throw new IllegalArgumentException("universityEmail is required for university students");
            }
            if (request.faculty() == null || request.faculty().isBlank()) {
                throw new IllegalArgumentException("faculty is required for university students");
            }
            if (request.batchYear() == null) {
                throw new IllegalArgumentException("batchYear is required for university students");
            }

            Tenant tenant = tenantRepository.findById(request.tenantId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Tenant (university) not found: " + request.tenantId()));

            // Domain validation: email must end with @{tenant.domain}
            String expectedSuffix = "@" + tenant.getDomain().toLowerCase();
            if (!request.universityEmail().toLowerCase().endsWith(expectedSuffix)) {
                throw new IllegalArgumentException(String.format(
                        "University email must end with '%s' (got: %s)",
                        expectedSuffix, request.universityEmail()));
            }

            profile.setFaculty(request.faculty());
            profile.setBatchYear(request.batchYear());
            profile.setUniversityEmail(request.universityEmail());

            // Upload ID card to Cloudinary
            if (idCard != null && !idCard.isEmpty()) {
                String idCardUrl = cloudinaryService.uploadFile(idCard);
                profile.setIdCardUrl(idCardUrl);
            } else if (profile.getIdCardUrl() == null) {
                // First registration and no ID card — required
                throw new IllegalArgumentException(
                        "University ID card photo is required for student registration");
            }
            // else: updating profile — existing ID card URL is kept

        } else {
            // ── Outside Attendee Path ────────────────────────────────────────
            // Clear student-specific fields if switching from student to outsider
            profile.setFaculty(null);
            profile.setBatchYear(null);
            profile.setUniversityEmail(null);
            profile.setIdCardUrl(null);
        }

        AttendeeProfile saved = profileRepository.save(profile);

        return new RegistrationResponse(
                saved.getId(),
                userId,
                saved.isStudent(),
                saved.getAddress(),
                saved.getFaculty(),
                saved.getBatchYear(),
                saved.getUniversityEmail(),
                saved.getIdCardUrl(),
                saved.isStudent()
                        ? "Student profile completed successfully"
                        : "Attendee profile completed successfully"
        );
    }
}
