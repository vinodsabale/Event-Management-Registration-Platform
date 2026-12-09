package com.eventplatform.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
    @NotBlank @Size(max = 120) String organizationName,
    @NotBlank @Pattern(regexp = "^[+]?[0-9() -]{7,20}$", message = "Phone number format is invalid") String phone,
    @Size(max = 2000) String description
) {}
