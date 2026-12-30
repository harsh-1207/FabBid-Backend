package com.fabbid.procurement.common.util;

import java.time.*;
import java.util.*;

public final class BusinessValues {
  private BusinessValues() {}

  public static OffsetDateTime now() {
    return OffsetDateTime.now(ZoneOffset.UTC);
  }

  public static String number(String prefix) {
    return prefix
        + "-"
        + UUID.randomUUID().toString().replace("-", "").substring(0, 24).toUpperCase(Locale.ROOT);
  }
}
