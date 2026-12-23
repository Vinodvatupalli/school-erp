package com.schoolerp.communication.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "messages")
public class NotificationMessage {
    @Id
    private UUID id;
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    @Column(nullable = false, length = 20)
    private String channel;
    @Column(nullable = false, length = 150)
    private String recipient;
    @Column(length = 150)
    private String subject;
    @Column(nullable = false, columnDefinition = "text")
    private String body;
    @Column(nullable = false, length = 20)
    private String status = "QUEUED";
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected NotificationMessage() {}

    public NotificationMessage(UUID id, UUID tenantId, UUID schoolId, String channel, String recipient, String subject, String body) {
        this.id = id;
        this.tenantId = tenantId;
        this.schoolId = schoolId;
        this.channel = channel;
        this.recipient = recipient;
        this.subject = subject;
        this.body = body;
    }

    public UUID getId() { return id; }
    public String getChannel() { return channel; }
    public String getRecipient() { return recipient; }
    public String getSubject() { return subject; }
    public String getBody() { return body; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
