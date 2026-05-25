package com.eventsphere.tenantadmin.customization.application.command;

import com.eventsphere.identity.entity.Tenant;
import com.eventsphere.identity.repository.TenantRepository;
import com.eventsphere.integration.cloudinary.CloudinaryService;
import com.eventsphere.tenantadmin.customization.dto.TenantCustomizationDto;
import com.eventsphere.tenantadmin.customization.dto.UpdateCustomizationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

/**
 * CQRS Command: Updates the portal customization settings for a tenant.
 * If a banner image file is provided, it is uploaded to Cloudinary first.
 */
@Service
public class UpdateCustomizationCommandHandler {

    private static final Logger log = LoggerFactory.getLogger(UpdateCustomizationCommandHandler.class);

    private final TenantRepository tenantRepository;
    private final CloudinaryService cloudinaryService;

    public UpdateCustomizationCommandHandler(TenantRepository tenantRepository,
                                             CloudinaryService cloudinaryService) {
        this.tenantRepository = tenantRepository;
        this.cloudinaryService = cloudinaryService;
    }

    @Transactional
    public TenantCustomizationDto handle(UUID tenantId,
                                         UpdateCustomizationRequest request,
                                         MultipartFile bannerFile) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tenant not found"));

        // Apply text fields only when they are explicitly provided
        if (request.welcomeMessage() != null) tenant.setWelcomeMessage(request.welcomeMessage());
        if (request.primaryColor() != null)   tenant.setPrimaryColor(request.primaryColor());
        if (request.secondaryColor() != null) tenant.setSecondaryColor(request.secondaryColor());

        // Banner image: uploaded file takes priority over URL string
        if (bannerFile != null && !bannerFile.isEmpty()) {
            try {
                String url = cloudinaryService.uploadFile(bannerFile);
                tenant.setBannerImageUrl(url);
            } catch (Exception ex) {
                log.error("Cloudinary upload failed for tenant {}", tenantId, ex);
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "Failed to upload banner image");
            }
        } else if (request.bannerImageUrl() != null) {
            tenant.setBannerImageUrl(request.bannerImageUrl());
        }

        tenantRepository.save(tenant);

        return new TenantCustomizationDto(
                tenant.getWelcomeMessage(),
                tenant.getPrimaryColor(),
                tenant.getSecondaryColor(),
                tenant.getBannerImageUrl(),
                tenant.getLogoUrl()
        );
    }
}
