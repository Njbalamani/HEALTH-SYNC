package com.healthsync.modules.notifications.entity;

import com.healthsync.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "notifications", indexes = {
        @Index(name = "idx_notification_recipient", columnList = "recipient_email"),
        @Index(name = "idx_notification_read", columnList = "read_at"),
        @Index(name = "idx_notification_created", columnList = "created_at")
})
public class Notification extends BaseEntity {

    public enum Type {
        APPOINTMENT, APPOINTMENT_REMINDER, LABORATORY, BILLING, PHARMACY_STOCK, STAFF, SYSTEM
    }

    public enum Channel {
        IN_APP, EMAIL, SMS, WEBSOCKET
    }

    @Column(name = "recipient_email", nullable = false, length = 255)
    private String recipientEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 40)
    private Type type;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false, length = 20)
    private Channel channel = Channel.IN_APP;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "message", nullable = false, columnDefinition = "text")
    private String message;

    @Column(name = "related_entity_id", length = 36)
    private UUID relatedEntityId;

    @Column(name = "link", length = 512)
    private String link;

    @Column(name = "read_at")
    private Instant readAt;
}
