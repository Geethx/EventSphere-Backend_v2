package com.eventsphere.domain.service;

import com.eventsphere.domain.Tenant;
import com.eventsphere.domain.TenantRepository;
import com.eventsphere.identity.dto.TenantPublicDto;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TenantService {

    private final TenantRepository tenantRepository;

    public TenantService(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    @Transactional(readOnly = true)
    public List<TenantPublicDto> listActiveTenants() {
        return tenantRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(TenantService::toPublicDto)
                .toList();
    }

    private static TenantPublicDto toPublicDto(Tenant tenant) {
        return new TenantPublicDto(tenant.getId(), tenant.getName(), tenant.getDomain());
    }
}
