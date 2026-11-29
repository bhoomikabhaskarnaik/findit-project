package com.findit.controller;

import com.findit.dto.Dtos.NotificationView;
import com.findit.model.User;
import com.findit.service.NotificationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notifications;

    public NotificationController(NotificationService notifications) {
        this.notifications = notifications;
    }

    @GetMapping
    public List<NotificationView> list(@AuthenticationPrincipal User user) { return notifications.list(user); }

    @GetMapping("/unread-count")
    public Map<String, Long> unread(@AuthenticationPrincipal User user) {
        return Map.of("count", notifications.unreadCount(user));
    }

    @PostMapping("/{id}/read")
    public void read(@AuthenticationPrincipal User user, @PathVariable Long id) { notifications.markRead(user, id); }

    @PostMapping("/read-all")
    public void readAll(@AuthenticationPrincipal User user) { notifications.markAllRead(user); }
}
