package com.findit.service;

import com.findit.dto.Dtos.NotificationView;
import com.findit.model.Notification;
import com.findit.model.User;
import com.findit.repository.NotificationRepository;
import com.findit.util.Errors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** In-app notifications only (shown by the bell icon in the frontend). */
@Service
@Transactional
public class NotificationService {
    private final NotificationRepository repo;

    public NotificationService(NotificationRepository repo) {
        this.repo = repo;
    }

    public void send(User user, String title, String message, String mapLink) {
        Notification n = new Notification();
        n.setUser(user);
        n.setTitle(title);
        n.setMessage(message);
        n.setMapLink(mapLink);
        repo.save(n);
    }

    @Transactional(readOnly = true)
    public List<NotificationView> list(User user) {
        return repo.findByUserOrderByCreatedAtDesc(user).stream()
                .map(n -> new NotificationView(n.getId(), n.getTitle(), n.getMessage(), n.getMapLink(), n.isSeen(), n.getCreatedAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public long unreadCount(User user) {
        return repo.countByUserAndSeenFalse(user);
    }

    public void markRead(User user, Long id) {
        Notification n = repo.findById(id).orElseThrow(() -> Errors.notFound("Notification not found"));
        if (!n.getUser().getId().equals(user.getId())) throw Errors.forbidden("Not your notification");
        n.setSeen(true);
    }

    public void markAllRead(User user) {
        repo.findByUserAndSeenFalse(user).forEach(n -> n.setSeen(true));
    }
}
