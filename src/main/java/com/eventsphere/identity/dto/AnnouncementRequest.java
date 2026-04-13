package com.eventsphere.identity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class AnnouncementRequest {

    @NotBlank
    private String message;

    private String color = "blue";

    @NotNull
    private LocalDate expiryDate;

    // --- Getters & Setters ---

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
}
