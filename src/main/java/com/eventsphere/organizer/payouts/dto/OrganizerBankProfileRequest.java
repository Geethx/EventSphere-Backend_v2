package com.eventsphere.organizer.payouts.dto;

import jakarta.validation.constraints.NotBlank;

public record OrganizerBankProfileRequest(
    @NotBlank String accountHolderName,
    @NotBlank String bankName,
    @NotBlank String accountNumber,
    String routingNumber
) {}
