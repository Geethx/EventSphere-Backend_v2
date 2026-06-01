package com.eventsphere.identity.repository;

import com.eventsphere.identity.entity.TenantAllowedDomain;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TenantAllowedDomainRepository extends JpaRepository<TenantAllowedDomain, TenantAllowedDomain.TenantAllowedDomainId> {
}
