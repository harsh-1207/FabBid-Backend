package com.fabbid.identity.notifications.repository;

import com.fabbid.identity.notifications.entity.Notification;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query("select e from Notification e where e.id = :id")
  Optional<Notification> findLockedById(
      @org.springframework.data.repository.query.Param("id") UUID id);

  List<Notification> findAllByCompanyId(UUID companyId);

  List<Notification> findAllByCompanyIdAndIsRead(UUID companyId, Boolean isRead);
}
