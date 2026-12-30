package com.fabbid.identity.companies.dto.request;

import jakarta.validation.constraints.*;

public record ChangePasswordRequest(
    @NotBlank String currentPassword,
    @NotBlank @Size(min = 12, max = 72) String newPassword,
    Long version) {}
