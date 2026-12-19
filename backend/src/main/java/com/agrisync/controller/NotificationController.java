package com.agrisync.controller;

import com.agrisync.dto.response.ApiResponse;
import com.agrisync.dto.response.DomainResponses.NotificationResponse;
import com.agrisync.entity.Notification;
import com.agrisync.exception.ResourceNotFoundException;
import com.agrisync.mapper.EntityMapper;
import com.agrisync.repository.NotificationRepository;
import com.agrisync.security.CurrentUser;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {
    private final NotificationRepository notificationRepository;
    private final EntityMapper mapper;

    public NotificationController(NotificationRepository notificationRepository, EntityMapper mapper) {
        this.notificationRepository = notificationRepository;
        this.mapper = mapper;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public ApiResponse<List<NotificationResponse>> list() {
        return ApiResponse.ok(notificationRepository.findByUserIdOrderByCreatedAtDesc(CurrentUser.id())
                .stream().map(mapper::toNotification).toList());
    }

    @PostMapping("/{id}/read")
    @Transactional
    public ApiResponse<NotificationResponse> markRead(@PathVariable Long id) {
        Notification n = notificationRepository.findByIdAndUserId(id, CurrentUser.id())
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found."));
        n.setRead(true);
        n.setReadAt(Instant.now());
        return ApiResponse.ok(mapper.toNotification(notificationRepository.save(n)));
    }

    @PostMapping("/read-all")
    @Transactional
    public ApiResponse<Void> markAllRead() {
        List<Notification> items = notificationRepository.findByUserIdOrderByCreatedAtDesc(CurrentUser.id());
        Instant now = Instant.now();
        for (Notification n : items) {
            if (!n.isRead()) {
                n.setRead(true);
                n.setReadAt(now);
            }
        }
        notificationRepository.saveAll(items);
        return ApiResponse.ok("All notifications marked as read.", null);
    }
}
