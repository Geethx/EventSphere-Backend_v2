package com.eventsphere.superadmin.campaigns.web;

import java.time.LocalDate;

public class NewsletterGenerationRequest {
    private LocalDate startDate;
    private LocalDate endDate;
    private String customMessage;
    private java.util.List<String> additionalRecipients;

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getCustomMessage() {
        return customMessage;
    }

    public void setCustomMessage(String customMessage) {
        this.customMessage = customMessage;
    }

    public java.util.List<String> getAdditionalRecipients() {
        return additionalRecipients;
    }

    public void setAdditionalRecipients(java.util.List<String> additionalRecipients) {
        this.additionalRecipients = additionalRecipients;
    }
}
