package com.eventsphere.tenantadmin.faculties.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateFacultyRequest(
        @NotBlank @Size(max = 255) String name,
        @Size(max = 50) String code
) {}
