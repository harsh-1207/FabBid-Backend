package com.fabbid.procurement.common.util;

import static com.fabbid.procurement.common.exception.ApiException.*;

import java.util.*;

public final class ApiPayload {
  private ApiPayload() {}

  public static Map<String, Object> map(Object... kv) {
    Map<String, Object> m = new LinkedHashMap<>();
    for (int i = 0; i < kv.length; i += 2) m.put((String) kv[i], kv[i + 1]);
    return m;
  }

  public static Map<String, Object> page(List<Map<String, Object>> all, int page, int size) {
    require(page >= 0 && size >= 1 && size <= 100, "Invalid page/size");
    int from = (int) Math.min((long) page * size, all.size()),
        to = Math.min(from + size, all.size());
    return map(
        "content",
        all.subList(from, to),
        "page",
        page,
        "size",
        size,
        "totalElements",
        all.size(),
        "totalPages",
        (all.size() + size - 1) / size);
  }
}
