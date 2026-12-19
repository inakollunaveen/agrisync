package com.agrisync.notification;

import com.agrisync.entity.Notification;
import com.agrisync.entity.User;
import com.agrisync.enums.NotificationType;
import com.agrisync.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public void send(User recipient,
                     String title,
                     String message,
                     NotificationType type,
                     String referenceType,
                     Long referenceId) {
        Notification notification = new Notification();
        notification.setUser(recipient);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setNotificationType(type);
        notification.setReferenceType(referenceType);
        notification.setReferenceId(referenceId);
        notification.setRead(false);
        notificationRepository.save(notification);
    }
}
