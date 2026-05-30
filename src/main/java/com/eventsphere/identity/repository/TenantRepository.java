package com.eventsphere.identity.repository;

import com.eventsphere.identity.entity.Tenant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantRepository extends JpaRepository<Tenant, UUID> {

    List<Tenant> findByActiveTrueOrderByNameAsc();

    Optional<Tenant> findFirstByDomainIgnoreCase(String domain);

    long countByActiveTrue();
}
