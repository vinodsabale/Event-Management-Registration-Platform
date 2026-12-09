package com.eventplatform.auth.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
    @NotBlank @Size(max = 120) String organizationName,
    @NotBlank @Email @Size(max = 190) String email,
    @NotBlank @Pattern(regexp = "^[+]?[0-9() -]{7,20}$", message = "Phone number format is invalid") String phone,
    @NotBlank @Size(min = 12, max = 72) @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{12,72}$", message = "Password must contain upper, lower, number and special character") String password,
    @Size(max = 2000) String description
) {}
