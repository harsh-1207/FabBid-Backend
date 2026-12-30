package com.fabbid.identity.companies.dto.response;

import com.fabbid.identity.companies.enums.VerificationStatus;
import com.fabbid.identity.documents.dto.response.CompanyDocumentResponse;
import java.util.*;

public record VerificationResponse(
    VerificationStatus verificationStatus, List<CompanyDocumentResponse> documents) {}
