package com.findit.repository;

import com.findit.model.Notification;
import com.findit.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserOrderByCreatedAtDesc(User user);
    long countByUserAndSeenFalse(User user);
    List<Notification> findByUserAndSeenFalse(User user);
}
