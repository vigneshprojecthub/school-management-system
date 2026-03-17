package com.schoolerp.repository;

import com.schoolerp.entity.Notification;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Page<Notification> findByTargetUserIdOrderBySentAtDesc(Long userId, Pageable pageable);
    long countByTargetUserIdAndRead(Long userId, boolean read);
}
