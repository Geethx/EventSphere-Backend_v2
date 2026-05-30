package com.eventsphere.tenantadmin.faculties.web;

import com.eventsphere.publicapi.tenants.dto.FacultyDto;
import com.eventsphere.tenantadmin.faculties.application.command.CreateFacultyCommandHandler;
import com.eventsphere.tenantadmin.faculties.application.command.DeleteFacultyCommandHandler;
import com.eventsphere.tenantadmin.faculties.application.query.GetTenantAdminFacultiesQueryHandler;
import com.eventsphere.tenantadmin.faculties.dto.CreateFacultyRequest;
import com.eventsphere.tenantadmin.shared.TenantAdminContextService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Tenant Admin Faculty Management — create and delete faculty entries.
 * The public read endpoint lives at /api/public/tenants/{tenantId}/faculties.
 */
@RestController
@RequestMapping("/api/v1/tenantadmin/faculties")
@PreAuthorize("hasRole('TENANT_ADMIN')")
public class TenantFacultyManagementController {

    private final TenantAdminContextService contextService;
    private final CreateFacultyCommandHandler createFacultyHandler;
    private final DeleteFacultyCommandHandler deleteFacultyHandler;
    private final GetTenantAdminFacultiesQueryHandler getFacultiesHandler;

    public TenantFacultyManagementController(
            TenantAdminContextService contextService,
            CreateFacultyCommandHandler createFacultyHandler,
            DeleteFacultyCommandHandler deleteFacultyHandler,
            GetTenantAdminFacultiesQueryHandler getFacultiesHandler) {
        this.contextService = contextService;
        this.createFacultyHandler = createFacultyHandler;
        this.deleteFacultyHandler = deleteFacultyHandler;
        this.getFacultiesHandler = getFacultiesHandler;
    }

    /**
     * GET /api/v1/tenantadmin/faculties
     * Returns all active faculties for the authenticated admin's tenant.
     */
    @GetMapping
    public List<FacultyDto> getFaculties(JwtAuthenticationToken token) {
        UUID tenantId = contextService.resolveTenantId(token);
        return getFacultiesHandler.handle(tenantId);
    }

    /**
     * POST /api/v1/tenantadmin/faculties
     * Adds a new faculty to the admin's institution.
     */
    @PostMapping
    public ResponseEntity<FacultyDto> createFaculty(
            @Valid @RequestBody CreateFacultyRequest request,
            JwtAuthenticationToken token) {
        UUID tenantId = contextService.resolveTenantId(token);
        FacultyDto created = createFacultyHandler.handle(tenantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * DELETE /api/v1/tenantadmin/faculties/{facultyId}
     * Soft-deactivates a faculty (active = false) to preserve historical references.
     */
    @DeleteMapping("/{facultyId}")
    public ResponseEntity<Void> deleteFaculty(
            @PathVariable UUID facultyId,
            JwtAuthenticationToken token) {
        UUID tenantId = contextService.resolveTenantId(token);
        deleteFacultyHandler.handle(facultyId, tenantId);
        return ResponseEntity.noContent().build();
    }
}
