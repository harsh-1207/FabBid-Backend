package com.fabbid.order.fulfillment.service;

import com.fabbid.order.fulfillment.dto.request.FeedbackRequest;
import com.fabbid.order.fulfillment.dto.request.ModerateFeedbackRequest;
import java.util.*;

public interface SupplierFeedbackService {
  Map<String, Object> feedbackEligibility(UUID id);

  Map<String, Object> getFeedback(UUID id);

  Map<String, Object> rate(UUID id, FeedbackRequest request);

  Map<String, Object> supplierRating(UUID id);

  Map<String, Object> moderate(UUID id, ModerateFeedbackRequest request);

  Map<String, Object> internalRating(UUID id);
}
