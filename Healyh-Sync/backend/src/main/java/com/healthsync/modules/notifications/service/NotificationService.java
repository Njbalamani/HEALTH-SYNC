package com.healthsync.modules.notifications.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.healthsync.common.ApiException;
import com.healthsync.modules.notifications.entity.Notification;
import com.healthsync.modules.notifications.repository.NotificationRepository;
import com.healthsync.security.SecurityUtils;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final SimpMessagingTemplate messagingTemplate;
    private final ObjectMapper objectMapper;
    private final SecurityUtils securityUtils;

    @Value("${healthsync.kafka.notification-topic}")
    private String notificationTopic;

    @Transactional
    public Notification create(String recipientEmail, Notification.Type type, String title, String message,
                               UUID relatedEntityId, String link) {
        Notification notification = new Notification();
        notification.setRecipientEmail(recipientEmail);
        notification.setType(type);
        notification.setChannel(Notification.Channel.WEBSOCKET);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setRelatedEntityId(relatedEntityId);
        notification.setLink(link);
        Notification saved = notificationRepository.save(notification);
        publish(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Notification> listForCurrentUser() {
        return notificationRepository.findByRecipientEmailOrderByCreatedAtDesc(securityUtils.currentUser().getEmail());
    }

    @Transactional(readOnly = true)
    public long unreadCount() {
        return notificationRepository.countByRecipientEmailAndReadAtIsNull(securityUtils.currentUser().getEmail());
    }

    @Transactional
    public void markRead(UUID notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> ApiException.notFound("Notification not found"));
        String email = securityUtils.currentUser().getEmail();
        if (!notification.getRecipientEmail().equals(email)) {
            throw ApiException.forbidden("Notification belongs to another user");
        }
        if (notification.getReadAt() == null) {
            notification.setReadAt(java.time.Instant.now());
            notificationRepository.save(notification);
        }
    }

    private void publish(Notification notification) {
        messagingTemplate.convertAndSend("/topic/notifications/" + notification.getRecipientEmail(), notification);
        try {
            kafkaTemplate.send(notificationTopic, notification.getId().toString(),
                    objectMapper.writeValueAsString(notification));
        } catch (Exception exception) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Notification publication failed");
        }
    }
}
