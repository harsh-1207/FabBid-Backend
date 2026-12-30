package com.fabbid.admin.company.dto.response;

import com.fabbid.admin.common.enums.Industry;
import com.fabbid.admin.company.enums.CompanyRole;
import com.fabbid.admin.company.enums.CompanyStatus;
import com.fabbid.admin.company.enums.VerificationStatus;
import java.time.*;
import java.util.*;

public record CompanyResponse(
    UUID id,
    String companyName,
    CompanyRole companyRole,
    String gstNumber,
    String registrationNumber,
    Industry industry,
    String website,
    String email,
    String contactNumber,
    String addressLine1,
    String addressLine2,
    String city,
    String stateName,
    String postalCode,
    String country,
    VerificationStatus verificationStatus,
    CompanyStatus status,
    Boolean emailVerified,
    OffsetDateTime lastLoginAt,
    Long version,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
