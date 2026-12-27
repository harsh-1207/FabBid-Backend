package com.fabbid.procurement.common.util;

import static com.fabbid.procurement.common.exception.ApiException.*;

import java.math.*;
import java.time.*;
import java.util.*;

public final class RequestValidation {
  private RequestValidation() {}

  public static String str(Map<String, ?> b, String k) {
    Object v = b.get(k);
    return v == null ? null : v.toString();
  }

  public static String optional(Map<String, ?> b, String k, int max) {
    return optional(str(b, k), k, max);
  }

  public static String optional(String v, String k, int max) {
    if (v == null || v.isBlank()) return null;
    require(v.length() <= max, k + " too long");
    return v.trim();
  }

  public static String required(Map<String, ?> b, String k, int max) {
    return required(str(b, k), k, max);
  }

  public static String required(String value, String k, int max) {
    String v = optional(value, k, max);
    require(v != null, k + " is required");
    return v;
  }

  public static UUID uuid(Map<String, ?> b, String k) {
    try {
      return UUID.fromString(required(b, k, 36));
    } catch (RuntimeException e) {
      throw bad("Invalid " + k);
    }
  }

  public static OffsetDateTime time(Map<String, ?> b, String k) {
    try {
      return OffsetDateTime.parse(required(b, k, 50)).withOffsetSameInstant(ZoneOffset.UTC);
    } catch (RuntimeException e) {
      throw bad("Invalid " + k);
    }
  }

  public static LocalDate date(Map<String, ?> b, String k) {
    String v = str(b, k);
    try {
      return v == null ? null : LocalDate.parse(v);
    } catch (RuntimeException e) {
      throw bad("Invalid " + k);
    }
  }

  public static BigDecimal decimal(
      Map<String, ?> b, String k, int p, int scale, boolean required, boolean positive) {
    String v = str(b, k);
    if (v == null && !required) return null;
    try {
      BigDecimal d = new BigDecimal(v).setScale(scale, RoundingMode.UNNECESSARY);
      require(d.precision() <= p && (positive ? d.signum() > 0 : d.signum() >= 0), "Invalid " + k);
      return d;
    } catch (RuntimeException e) {
      throw bad("Invalid " + k);
    }
  }

  public static <E extends Enum<E>> E enumValue(Map<String, ?> b, String k, Class<E> c) {
    String v = required(b, k, 80);
    try {
      return Enum.valueOf(c, v);
    } catch (RuntimeException ex) {
      throw bad("Invalid " + k);
    }
  }

  public static int integer(Map<String, ?> b, String k, int min, int max) {
    try {
      int n = new BigDecimal(required(b, k, 40)).intValueExact();
      require(n >= min && n <= max, "Invalid " + k);
      return n;
    } catch (RuntimeException e) {
      throw bad("Invalid " + k);
    }
  }

  public static void version(Map<String, ?> b, Long version) {
    Object v = b.get("version");
    if (v != null)
      state(Long.toString(version == null ? 0 : version).equals(v.toString()), "Stale version");
  }

  public static void version(Long requested, Long actual) {
    if (requested != null) state(Objects.equals(requested, actual == null ? 0L : actual), "Stale version");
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

  public static String reason(String reason, String remarks) {
    return reason != null ? required(reason, "reason", 1000) : required(remarks, "remarks", 1000);
  }

  public static String reason(Map<String, ?> b) {
    return required(b, b.containsKey("reason") ? "reason" : "remarks", 1000);
  }
}
