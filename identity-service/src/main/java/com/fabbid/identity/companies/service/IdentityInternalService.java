package com.fabbid.identity.companies.service;

import com.fabbid.identity.companies.enums.Industry;
import java.util.*;

public interface IdentityInternalService {
  Map<String, Object> eligibility(UUID id);

  Map<String, Object> matching(Industry industry);

  Map<String, Object> supplierProfile(UUID id);
}
