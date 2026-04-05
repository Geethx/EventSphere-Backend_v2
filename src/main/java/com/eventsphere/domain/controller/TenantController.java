package com.eventsphere.domain.controller;

import com.eventsphere.domain.service.PartnershipRequestService;
import com.eventsphere.domain.service.TenantService;
import com.eventsphere.identity.dto.PartnershipRequestDto;
import com.eventsphere.identity.dto.TenantPublicDto;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
@Validated
public class TenantController {

    private final TenantService tenantService;
    private final PartnershipRequestService partnershipRequestService;

    public TenantController(TenantService tenantService, PartnershipRequestService partnershipRequestService) {
        this.tenantService = tenantService;
        this.partnershipRequestService = partnershipRequestService;
    }

    @GetMapping("/tenants")
    public List<TenantPublicDto> listTenants() {
        return tenantService.listActiveTenants();
    }

    @PostMapping("/partnership-requests")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void submitPartnershipRequest(@Valid @RequestBody PartnershipRequestDto body) {
        partnershipRequestService.submit(body);
    }
}
