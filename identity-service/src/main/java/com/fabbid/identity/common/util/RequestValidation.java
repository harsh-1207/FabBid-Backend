package com.fabbid.identity.common.util;

import static com.fabbid.identity.common.exception.ApiException.*;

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

  public static <E extends Enum<E>> E enumValue(Map<String, ?> b, String k, Class<E> c) {
    String v = required(b, k, 80);
    try {
      return Enum.valueOf(c, v);
    } catch (RuntimeException ex) {
      throw bad("Invalid " + k);
    }
  }

  public static <E extends Enum<E>> E optionalEnum(Map<String, ?> b, String k, Class<E> c) {
    return b.get(k) == null ? null : enumValue(b, k, c);
  }

  public static void version(Map<String, ?> b, Long version) {
    Object v = b.get("version");
    if (v != null)
      state(Long.toString(version == null ? 0 : version).equals(v.toString()), "Stale version");
  }

  public static void version(Long requested, Long actual) {
    if (requested != null) state(Objects.equals(requested, actual == null ? 0L : actual), "Stale version");
  }

  public static String reason(String reason, String remarks) {
    return reason != null ? required(reason, "reason", 1000) : required(remarks, "remarks", 1000);
  }

  public static String reason(Map<String, ?> b) {
    return required(b, b.containsKey("reason") ? "reason" : "remarks", 1000);
  }
}
