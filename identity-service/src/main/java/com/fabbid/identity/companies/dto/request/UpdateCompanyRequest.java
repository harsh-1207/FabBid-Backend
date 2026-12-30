package com.fabbid.identity.companies.dto.request;

import com.fabbid.identity.companies.enums.Industry;
import com.fasterxml.jackson.annotation.JsonSetter;
import java.util.LinkedHashMap;
import java.util.Map;

public class UpdateCompanyRequest {
  private final Map<String, Object> changes = new LinkedHashMap<>();

  @JsonSetter("companyName")
  public void setCompanyName(String value) {
    changes.put("companyName", value);
  }

  @JsonSetter("gstNumber")
  public void setGstNumber(String value) {
    changes.put("gstNumber", value);
  }

  @JsonSetter("registrationNumber")
  public void setRegistrationNumber(String value) {
    changes.put("registrationNumber", value);
  }

  @JsonSetter("industry")
  public void setIndustry(Industry value) {
    changes.put("industry", value);
  }

  @JsonSetter("website")
  public void setWebsite(String value) {
    changes.put("website", value);
  }

  @JsonSetter("contactNumber")
  public void setContactNumber(String value) {
    changes.put("contactNumber", value);
  }

  @JsonSetter("addressLine1")
  public void setAddressLine1(String value) {
    changes.put("addressLine1", value);
  }

  @JsonSetter("addressLine2")
  public void setAddressLine2(String value) {
    changes.put("addressLine2", value);
  }

  @JsonSetter("city")
  public void setCity(String value) {
    changes.put("city", value);
  }

  @JsonSetter("stateName")
  public void setStateName(String value) {
    changes.put("stateName", value);
  }

  @JsonSetter("postalCode")
  public void setPostalCode(String value) {
    changes.put("postalCode", value);
  }

  @JsonSetter("country")
  public void setCountry(String value) {
    changes.put("country", value);
  }

  @JsonSetter("version")
  public void setVersion(Long value) {
    changes.put("version", value);
  }

  public Map<String, Object> toMap() {
    return new LinkedHashMap<>(changes);
  }
}
