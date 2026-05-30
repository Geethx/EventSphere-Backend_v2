package com.eventsphere.publicapi.tenants.application.query;

import com.eventsphere.identity.repository.TenantRepository;
import com.eventsphere.publicapi.tenants.dto.FacultyDto;
import com.eventsphere.publicapi.tenants.repository.FacultyRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

/**
 * CQRS Query: Returns all active faculties for a given public tenant.
 */
@Service
public class GetFacultiesQueryHandler {

    private final FacultyRepository facultyRepository;
    private final TenantRepository tenantRepository;

    public GetFacultiesQueryHandler(FacultyRepository facultyRepository,
                                    TenantRepository tenantRepository) {
        this.facultyRepository = facultyRepository;
        this.tenantRepository = tenantRepository;
    }

    @Transactional(readOnly = true)
    public List<FacultyDto> handle(UUID tenantId) {
        if (!tenantRepository.existsById(tenantId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Tenant not found: " + tenantId);
        }
        return facultyRepository.findByTenantIdAndActiveTrue(tenantId)
                .stream()
                .map(f -> new FacultyDto(f.getId(), f.getName(), f.getCode()))
                .toList();
    }
}
