package com.fabbid.identity.notifications.service.impl;

import static com.fabbid.identity.common.exception.ApiException.*;
import static com.fabbid.identity.common.util.ApiPayload.map;
import static com.fabbid.identity.common.util.ApiPayload.page;
import static com.fabbid.identity.common.util.BusinessValues.now;
import static com.fabbid.identity.common.util.RequestValidation.enumValue;
import static com.fabbid.identity.common.util.RequestValidation.required;
import static com.fabbid.identity.common.util.RequestValidation.uuid;

import com.fabbid.identity.common.exception.ApiException;
import com.fabbid.identity.common.security.Actor;
import com.fabbid.identity.companies.entity.Company;
import com.fabbid.identity.companies.enums.CompanyStatus;
import com.fabbid.identity.companies.repository.CompanyRepository;
import com.fabbid.identity.notifications.dto.mapper.NotificationMapper;
import com.fabbid.identity.notifications.dto.mapper.NotificationsRequestMapper;
import com.fabbid.identity.notifications.dto.request.NotificationRequest;
import com.fabbid.identity.notifications.entity.Notification;
import com.fabbid.identity.notifications.enums.NotificationReferenceModule;
import com.fabbid.identity.notifications.repository.NotificationRepository;
import com.fabbid.identity.notifications.service.NotificationService;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationServiceImpl implements NotificationService {
  private final CompanyRepository companyRepository;
  private final NotificationRepository notificationRepository;

  public NotificationServiceImpl(CompanyRepository companyRepository,
      NotificationRepository notificationRepository) {
    this.companyRepository = companyRepository;
    this.notificationRepository = notificationRepository;
  }

  @Transactional
  public Map<String, Object> inbox(boolean unread, int page, int size) {
    return page(
        NotificationMapper.toMaps(
            notificationRepository.findAllByCompanyId(active().id).stream()
                .filter(n -> !unread || !n.isRead)
                .sorted(Comparator.comparing((Notification n) -> n.createdAt).reversed())
                .toList()),
        page,
        size);
  }

  @Transactional
  public Map<String, Object> count() {
    return map(
        "unreadCount",
        notificationRepository.findAllByCompanyIdAndIsRead(active().id, false).size());
  }

  @Transactional
  public Map<String, Object> read(UUID id) {
    var n = notificationRepository.findLockedById(id).orElseThrow(ApiException::notFound);
    if (!Objects.equals(n.companyId, active().id)) throw notFound();
    if (!n.isRead) {
      n.isRead = true;
      n.readAt = now();
    }
    return NotificationMapper.toMap(n);
  }

  @Transactional
  public void delete(UUID id) {
    var n = notificationRepository.findLockedById(id).orElseThrow(ApiException::notFound);
    if (!Objects.equals(n.companyId, active().id)) throw notFound();
    notificationRepository.delete(n);
  }

  @Transactional
  public Map<String, Object> readAll() {
    var ns = notificationRepository.findAllByCompanyIdAndIsRead(active().id, false);
    for (var n : ns) {
      n.isRead = true;
      n.readAt = now();
    }
    return map("updated", ns.size());
  }

  @Transactional
  public Map<String, Object> internalNotice(NotificationRequest request) {
    Map<String, Object> b = NotificationsRequestMapper.toFields(request);
    Actor.current().service("procurement-service", "auction-service", "order-service");
    UUID id = uuid(b, "companyId");
    companyRepository.findById(id).orElseThrow(ApiException::notFound);
    var m = enumValue(b, "referenceModule", NotificationReferenceModule.class);
    UUID ref = uuid(b, "referenceId");
    notice(id, required(b, "title", 255), required(b, "message", 10000), m, ref);
    return map("created", true);
  }

  private Company active() {
    Actor a = Actor.current().role("BUYER", "SUPPLIER", "ADMIN");
    Company c = companyRepository.findById(a.id()).orElseThrow(ApiException::notFound);
    if (c.status != CompanyStatus.ACTIVE || !c.companyRole.name().equals(a.role()))
      throw forbidden();
    return c;
  }

  private void notice(
      UUID recipient, String title, String message, NotificationReferenceModule module, UUID ref) {
    Notification n = new Notification();
    n.companyId = recipient;
    n.title = title;
    n.message = message;
    n.referenceModule = module;
    n.referenceId = ref;
    notificationRepository.save(n);
  }
}
