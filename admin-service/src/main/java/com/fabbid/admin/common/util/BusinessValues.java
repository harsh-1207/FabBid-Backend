package com.fabbid.admin.common.util;

import java.time.*;

public final class BusinessValues {
  private BusinessValues() {}

  public static OffsetDateTime now() {
    return OffsetDateTime.now(ZoneOffset.UTC);
  }
}
