package com.eventsphere.identity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class OnboardTenantRequest {

    @NotBlank
    private String universityName;

    @NotBlank
    private String domain;

    private String primaryColor = "#3b82f6";

    private String logoUrl;

    @NotBlank
    private String adminFullName;

    @NotBlank
    private String adminDesignation;

    @NotBlank
    @Email
    private String adminEmail;

    // --- Getters & Setters ---

    public String getUniversityName() { return universityName; }
    public void setUniversityName(String universityName) { this.universityName = universityName; }

    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }

    public String getPrimaryColor() { return primaryColor; }
    public void setPrimaryColor(String primaryColor) { this.primaryColor = primaryColor; }

    public String getLogoUrl() { return logoUrl; }
    public void setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }

    public String getAdminFullName() { return adminFullName; }
    public void setAdminFullName(String adminFullName) { this.adminFullName = adminFullName; }

    public String getAdminDesignation() { return adminDesignation; }
    public void setAdminDesignation(String adminDesignation) { this.adminDesignation = adminDesignation; }

    public String getAdminEmail() { return adminEmail; }
    public void setAdminEmail(String adminEmail) { this.adminEmail = adminEmail; }
}
