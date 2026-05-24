package com.eventsphere.domain;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantRepository extends JpaRepository<Tenant, UUID> {

    List<Tenant> findByActiveTrueOrderByNameAsc();

    java.util.Optional<Tenant> findByDomainIgnoreCase(String domain);
}
