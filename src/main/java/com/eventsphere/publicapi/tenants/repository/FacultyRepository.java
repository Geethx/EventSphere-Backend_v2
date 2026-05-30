package com.eventsphere.publicapi.tenants.repository;

import com.eventsphere.publicapi.tenants.entity.Faculty;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FacultyRepository extends JpaRepository<Faculty, UUID> {

    /** Returns all active faculties for a given tenant. */
    List<Faculty> findByTenantIdAndActiveTrue(UUID tenantId);

    boolean existsByTenantIdAndNameIgnoreCase(UUID tenantId, String name);
}
