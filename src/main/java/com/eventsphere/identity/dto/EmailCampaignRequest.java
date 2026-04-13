package com.eventsphere.identity.dto;

import jakarta.validation.constraints.NotBlank;

public class EmailCampaignRequest {

    private String targetRole = "All Users";
    private String targetUniversity = "All Universities";
    private String dateFrom;
    private String dateTo;

    @NotBlank
    private String subject;

    @NotBlank
    private String body;

    // --- Getters & Setters ---

    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }

    public String getTargetUniversity() { return targetUniversity; }
    public void setTargetUniversity(String targetUniversity) { this.targetUniversity = targetUniversity; }

    public String getDateFrom() { return dateFrom; }
    public void setDateFrom(String dateFrom) { this.dateFrom = dateFrom; }

    public String getDateTo() { return dateTo; }
    public void setDateTo(String dateTo) { this.dateTo = dateTo; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
}
