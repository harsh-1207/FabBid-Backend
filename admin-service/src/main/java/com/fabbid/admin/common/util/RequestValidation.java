package com.fabbid.admin.common.util;

import static com.fabbid.admin.common.exception.ApiException.*;

import java.util.*;

public final class RequestValidation {
  private RequestValidation() {}

  public static String str(Map<String, ?> b, String k) {
    Object v = b.get(k);
    return v == null ? null : v.toString();
  }

  @SuppressWarnings("unchecked")
  public static List<Map<String, Object>> items(Map<String, ?> b, String k) {
    Object val = b.get(k);
    if (val == null) return List.of();
    require(val instanceof List<?>, "Invalid " + k);
    List<?> l = (List<?>) val;
    require(l.size() <= 500 && l.stream().allMatch(x -> x instanceof Map), "Invalid " + k);
    return (List<Map<String, Object>>) (List<?>) l;
  }
}
