package com.eventsphere.domain.service;

import com.eventsphere.domain.*;
import com.eventsphere.domain.dto.*;
import com.eventsphere.identity.entity.*;
import com.eventsphere.identity.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class TenantAdminService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final DisputeRepository disputeRepository;
    private final FacultyRepository facultyRepository;
    private final TenantRepository tenantRepository;

    public TenantAdminService(UserRepository userRepository, EventRepository eventRepository, DisputeRepository disputeRepository, FacultyRepository facultyRepository, TenantRepository tenantRepository) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.disputeRepository = disputeRepository;
        this.facultyRepository = facultyRepository;
        this.tenantRepository = tenantRepository;
    }

    public DashboardStatsDto getDashboardStats(UUID tenantId) {
        long students = userRepository.countByTenantIdAndRole(tenantId, Role.ATTENDEE);
        long organizers = userRepository.countByTenantIdAndRoleAndStatus(tenantId, Role.ORGANIZER, UserStatus.ACTIVE);
        long events = eventRepository.countByTenantIdAndEventDateAfter(tenantId, LocalDate.now());
        
        // Mock sales data
        List<SalesDataDto> salesData = List.of(
            new SalesDataDto("Mon", 400),
            new SalesDataDto("Tue", 300),
            new SalesDataDto("Wed", 550),
            new SalesDataDto("Thu", 480),
            new SalesDataDto("Fri", 700),
            new SalesDataDto("Sat", 900),
            new SalesDataDto("Sun", 850)
        );

        return new DashboardStatsDto(students, organizers, events, salesData);
    }

    public List<OrganizerRequestDto> getPendingOrganizers(UUID tenantId) {
        return userRepository.findByTenantIdAndRoleAndStatus(tenantId, Role.ORGANIZER, UserStatus.PENDING)
                .stream()
                // Use a real date if added to User entity
                .map(u -> new OrganizerRequestDto(
                        u.getId(),
                        u.getFullName(),
                        u.getEmail(),
                        u.getPhone(),
                        u.getOrganizerProfile() != null ? u.getOrganizerProfile().getClubName() : "N/A",
                        u.getOrganizerProfile() != null ? u.getOrganizerProfile().getDescription() : "",
                        "2026-04-01",
                        u.getOrganizerProfile() != null ? u.getOrganizerProfile().getApprovalDocumentUrl() : null
                ))
                .collect(Collectors.toList());
    }

    public void approveOrganizer(UUID id) {
        User u = userRepository.findById(id).orElseThrow();
        u.setStatus(UserStatus.ACTIVE);
    }

    public void rejectOrganizer(UUID id) {
        userRepository.deleteById(id);
    }

    public List<EventDto> getPendingEvents(UUID tenantId) {
        return eventRepository.findByTenantIdAndStatus(tenantId, "PENDING")
                .stream()
                .map(e -> new EventDto(
                        e.getId(),
                        e.getTitle(),
                        e.getOrganizer().getFullName(),
                        e.getCategory(),
                        e.getEventDate() != null ? e.getEventDate().toString() : "N/A",
                        e.getEventTime(),
                        e.getVenue(),
                        e.getCapacity(),
                        e.getAudience(),
                        e.getStatus(),
                        e.getUniversityApprovalDocUrl(),
                        e.getCoverImageUrl()
                ))
                .collect(Collectors.toList());
    }

    public void approveEvent(UUID id) {
        Event e = eventRepository.findById(id).orElseThrow();
        e.setStatus("APPROVED");
    }

    public void rejectEvent(UUID id) {
        Event e = eventRepository.findById(id).orElseThrow();
        e.setStatus("REJECTED");
    }

    public List<DisputeDto> getDisputes(UUID tenantId) {
        return disputeRepository.findByTenantIdOrderByReportDateDesc(tenantId)
                .stream()
                .map(d -> new DisputeDto(
                        d.getId(),
                        d.getReportedOrganizer().getFullName(),
                        d.getEvent().getTitle(),
                        d.getReason(),
                        d.getStatus(),
                        d.getReportDate().toString()
                ))
                .collect(Collectors.toList());
    }

    public void updateDisputeStatus(UUID id, String status) {
        Dispute d = disputeRepository.findById(id).orElseThrow();
        d.setStatus(status);
    }

    public void warnOrganizer(UUID id) {
        // Send email or log warning. Mocking implementation for now.
        Dispute d = disputeRepository.findById(id).orElseThrow();
        System.out.println("Warning sent to organizer: " + d.getReportedOrganizer().getEmail());
    }

    public void suspendOrganizer(UUID id) {
        Dispute d = disputeRepository.findById(id).orElseThrow();
        d.setStatus("Suspended");
        d.getReportedOrganizer().setStatus(UserStatus.SUSPENDED);
    }

    public TenantSettingsDto getTenantSettings(UUID tenantId, User currentUser) {
        Tenant t = tenantRepository.findById(tenantId).orElseThrow();
        List<FacultyDto> faculties = facultyRepository.findByTenantId(tenantId)
                .stream()
                .map(f -> new FacultyDto(f.getId(), f.getName()))
                .collect(Collectors.toList());

        String contactEmail = t.getContactEmail() != null && !t.getContactEmail().isEmpty() 
            ? t.getContactEmail() 
            : currentUser.getEmail();

        return new TenantSettingsDto(
                t.getName(),
                t.getDomain(),
                contactEmail,
                t.getAddress() != null ? t.getAddress() : "",
                t.getPrimaryColor(),
                t.getSecondaryColor(),
                t.getBannerImageUrl(),
                t.getWelcomeMessage(),
                faculties
        );
    }

    public void updateTenantSettings(UUID tenantId, TenantSettingsDto req) {
        Tenant t = tenantRepository.findById(tenantId).orElseThrow();
        t.setName(req.name());
        t.setDomain(req.domain());
        t.setPrimaryColor(req.primaryColor());
        t.setSecondaryColor(req.secondaryColor());
        t.setBannerImageUrl(req.bannerImageUrl());
        t.setWelcomeMessage(req.welcomeMessage());
        t.setContactEmail(req.contactEmail());
        t.setAddress(req.address());

        facultyRepository.deleteByTenantId(tenantId);
        facultyRepository.flush();
        if (req.faculties() != null && !req.faculties().isEmpty()) {
            List<Faculty> newFaculties = req.faculties().stream().map(f -> {
                Faculty fac = new Faculty();
                fac.setName(f.name());
                fac.setTenant(t);
                return fac;
            }).collect(Collectors.toList());
            facultyRepository.saveAll(newFaculties);
        }
    }
}
