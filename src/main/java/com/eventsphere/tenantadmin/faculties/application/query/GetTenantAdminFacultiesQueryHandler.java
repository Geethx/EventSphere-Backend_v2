package com.eventsphere.tenantadmin.faculties.application.query;

import com.eventsphere.publicapi.tenants.dto.FacultyDto;
import com.eventsphere.publicapi.tenants.repository.FacultyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * CQRS Query Handler — returns all active faculties for a given tenant.
 *
 * <p>Named {@code GetTenantAdminFacultiesQueryHandler} (not the shorter
 * {@code GetFacultiesQueryHandler}) to avoid a Spring bean-name collision with
 * the identically-named handler that already exists in the {@code publicapi} module.
 */
@Service
public class GetTenantAdminFacultiesQueryHandler {

    private final FacultyRepository facultyRepository;

    public GetTenantAdminFacultiesQueryHandler(FacultyRepository facultyRepository) {
        this.facultyRepository = facultyRepository;
    }

    @Transactional(readOnly = true)
    public List<FacultyDto> handle(UUID tenantId) {
        return facultyRepository.findByTenantIdAndActiveTrue(tenantId)
                .stream()
                .map(f -> new FacultyDto(f.getId(), f.getName(), f.getCode()))
                .toList();
    }
}
