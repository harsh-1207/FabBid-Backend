package com.fabbid.admin.rfq.feign;

import com.fabbid.admin.common.dto.response.ContentResponse;
import com.fabbid.admin.common.dto.response.PageResponse;
import com.fabbid.admin.common.enums.Industry;
import com.fabbid.admin.rfq.dto.request.ChangeRfqStatusRequest;
import com.fabbid.admin.rfq.dto.request.RfqRequest;
import com.fabbid.admin.rfq.dto.response.RfqDetailsResponse;
import com.fabbid.admin.rfq.dto.response.RfqItemDetailsResponse;
import com.fabbid.admin.rfq.dto.response.RfqResponse;
import com.fabbid.admin.rfq.dto.response.RfqStatusHistoryResponse;
import com.fabbid.admin.rfq.enums.RfqStatus;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(
    name = "procurement-service",
    contextId = "adminProcurementClient",
    url = "${fabbid.gateway}")
public interface RfqClient {
  @GetMapping("/api/v1/procurement-administration/rfqs")
  PageResponse<RfqResponse> rfqAdminList(
      @RequestParam(value = "status", required = false) RfqStatus status,
      @RequestParam(value = "industry", required = false) Industry industry,
      @RequestParam(value = "q", required = false) String q,
      @RequestParam(value = "page", defaultValue = "0") int page,
      @RequestParam(value = "size", defaultValue = "20") int size);

  @GetMapping("/api/v1/procurement-administration/rfqs/{id}")
  RfqDetailsResponse rfqAdminDetail(@PathVariable("id") UUID id);

  @GetMapping("/api/v1/procurement-administration/rfqs/{id}/items")
  ContentResponse<RfqItemDetailsResponse> rfqAdminItems(@PathVariable("id") UUID id);

  @GetMapping("/api/v1/procurement-administration/rfqs/{id}/status-history")
  ContentResponse<RfqStatusHistoryResponse> rfqAdminHistory(@PathVariable("id") UUID id);

  @PutMapping("/api/v1/procurement-administration/rfqs/{id}")
  RfqDetailsResponse rfqAdminUpdate(
      @PathVariable("id") UUID id, @RequestBody @Valid RfqRequest request);

  @PatchMapping("/api/v1/procurement-administration/rfqs/{id}/status")
  RfqDetailsResponse rfqAdminChangeStatus(
      @PathVariable("id") UUID id,
      @RequestBody @Valid ChangeRfqStatusRequest request);
}
