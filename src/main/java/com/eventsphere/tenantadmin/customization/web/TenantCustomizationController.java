package com.eventsphere.tenantadmin.customization.web;

import com.eventsphere.tenantadmin.customization.application.command.UpdateCustomizationCommandHandler;
import com.eventsphere.tenantadmin.customization.application.query.GetCustomizationQueryHandler;
import com.eventsphere.tenantadmin.customization.dto.TenantCustomizationDto;
import com.eventsphere.tenantadmin.customization.dto.UpdateCustomizationRequest;
import com.eventsphere.tenantadmin.shared.TenantAdminContextService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * Tenant Admin Portal Customizer — read and update branding settings.
 */
@RestController
@RequestMapping("/api/v1/tenantadmin/customization")
@PreAuthorize("hasRole('TENANT_ADMIN')")
public class TenantCustomizationController {

    private final TenantAdminContextService contextService;
    private final GetCustomizationQueryHandler getCustomizationHandler;
    private final UpdateCustomizationCommandHandler updateCustomizationHandler;

    public TenantCustomizationController(
            TenantAdminContextService contextService,
            GetCustomizationQueryHandler getCustomizationHandler,
            UpdateCustomizationCommandHandler updateCustomizationHandler) {
        this.contextService = contextService;
        this.getCustomizationHandler = getCustomizationHandler;
        this.updateCustomizationHandler = updateCustomizationHandler;
    }

    /** GET /api/v1/tenantadmin/customization */
    @GetMapping
    public ResponseEntity<TenantCustomizationDto> getCustomization(JwtAuthenticationToken token) {
        UUID tenantId = contextService.resolveTenantId(token);
        return ResponseEntity.ok(getCustomizationHandler.handle(tenantId));
    }

    /**
     * PUT /api/v1/tenantadmin/customization
     *
     * <p>Accepts {@code multipart/form-data} so callers can optionally upload a banner image.
     * If no file is uploaded, the {@code bannerImageUrl} field in the JSON part is used instead.
     *
     * @param bannerFile optional banner image file (Cloudinary upload)
     * @param welcomeMessage portal welcome heading
     * @param primaryColor  hex or CSS colour string
     * @param secondaryColor hex or CSS colour string
     * @param bannerImageUrl fallback URL when no file is uploaded
     */
    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TenantCustomizationDto> updateCustomization(
            JwtAuthenticationToken token,
            @RequestPart(value = "bannerFile", required = false) MultipartFile bannerFile,
            @RequestParam(required = false) String welcomeMessage,
            @RequestParam(required = false) String primaryColor,
            @RequestParam(required = false) String secondaryColor,
            @RequestParam(required = false) String bannerImageUrl) {

        UUID tenantId = contextService.resolveTenantId(token);
        UpdateCustomizationRequest request =
                new UpdateCustomizationRequest(welcomeMessage, primaryColor, secondaryColor, bannerImageUrl);

        return ResponseEntity.ok(updateCustomizationHandler.handle(tenantId, request, bannerFile));
    }
}
