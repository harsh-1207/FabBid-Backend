package com.fabbid.identity.auth.dto.request;

import com.fabbid.identity.companies.enums.CompanyRole;
import com.fabbid.identity.companies.enums.Industry;
import jakarta.validation.constraints.*;

public record RegisterRequest(
    @NotBlank @Size(max = 200) String companyName,
    @NotNull CompanyRole companyRole,
    @NotBlank @Email @Size(max = 255) String email,
    @NotBlank @Size(min = 12, max = 72) String password,
    @NotBlank @Size(max = 15) String gstNumber,
    @NotBlank @Size(max = 100) String registrationNumber,
    Industry industry,
    String website,
    String contactNumber,
    String addressLine1,
    String addressLine2,
    String city,
    String stateName,
    String postalCode,
    String country) {}
