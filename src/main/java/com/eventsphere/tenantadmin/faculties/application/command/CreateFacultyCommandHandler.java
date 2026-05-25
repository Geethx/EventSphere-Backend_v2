package com.eventsphere.tenantadmin.faculties.application.command;

import com.eventsphere.identity.entity.Tenant;
import com.eventsphere.identity.repository.TenantRepository;
import com.eventsphere.publicapi.tenants.dto.FacultyDto;
import com.eventsphere.publicapi.tenants.entity.Faculty;
import com.eventsphere.publicapi.tenants.repository.FacultyRepository;
import com.eventsphere.tenantadmin.faculties.dto.CreateFacultyRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

/**
 * CQRS Command: Creates a new faculty entry for a tenant.
 */
@Service
public class CreateFacultyCommandHandler {

    private final FacultyRepository facultyRepository;
    private final TenantRepository tenantRepository;

    public CreateFacultyCommandHandler(FacultyRepository facultyRepository,
                                       TenantRepository tenantRepository) {
        this.facultyRepository = facultyRepository;
        this.tenantRepository = tenantRepository;
    }

    @Transactional
    public FacultyDto handle(UUID tenantId, CreateFacultyRequest request) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tenant not found"));

        if (facultyRepository.existsByTenantIdAndNameIgnoreCase(tenantId, request.name())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A faculty with this name already exists in your institution");
        }

        Faculty faculty = new Faculty();
        faculty.setTenant(tenant);
        faculty.setName(request.name());
        faculty.setCode(request.code());
        faculty.setActive(true);

        Faculty saved = facultyRepository.save(faculty);
        return new FacultyDto(saved.getId(), saved.getName(), saved.getCode());
    }
}
