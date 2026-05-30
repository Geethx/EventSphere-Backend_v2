package com.eventsphere.superadmin.campaigns.web;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public class GeneralCampaignRequest {
    @NotBlank
    private String subject;
    
    @NotBlank
    private String body;
    
    private String targetRole;
    private String targetUniversity;

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }

    public String getTargetUniversity() { return targetUniversity; }
    public void setTargetUniversity(String targetUniversity) { this.targetUniversity = targetUniversity; }
}
