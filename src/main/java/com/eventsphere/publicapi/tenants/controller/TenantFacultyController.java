package com.eventsphere.publicapi.tenants.controller;

import com.eventsphere.publicapi.tenants.application.query.GetFacultiesQueryHandler;
import com.eventsphere.publicapi.tenants.dto.FacultyDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Public endpoint: returns faculty list for a university tenant.
 * No authentication required — used by registration and event-creation dropdowns.
 */
@RestController
@RequestMapping("/api/public/tenants")
public class TenantFacultyController {

    private final GetFacultiesQueryHandler getFacultiesQueryHandler;

    public TenantFacultyController(GetFacultiesQueryHandler getFacultiesQueryHandler) {
        this.getFacultiesQueryHandler = getFacultiesQueryHandler;
    }

    /**
     * GET /api/public/tenants/{tenantId}/faculties
     */
    @GetMapping("/{tenantId}/faculties")
    public ResponseEntity<List<FacultyDto>> getFaculties(@PathVariable UUID tenantId) {
        return ResponseEntity.ok(getFacultiesQueryHandler.handle(tenantId));
    }
}
