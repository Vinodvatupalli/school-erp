package com.schoolerp.communication.controller;

import com.schoolerp.common.security.SchoolAccess;
import com.schoolerp.common.security.TenantContext;
import com.schoolerp.communication.domain.NotificationMessage;
import com.schoolerp.communication.repository.NotificationMessageRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
public class CommunicationController {

    public record SendNotificationRequest(@NotNull UUID schoolId, @NotBlank String channel,
                                          @NotBlank String recipient, String subject, @NotBlank String body) {}

    private final NotificationMessageRepository messages;
    private final SchoolAccess access;

    public CommunicationController(NotificationMessageRepository messages, SchoolAccess access) {
        this.messages = messages;
        this.access = access;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PRINCIPAL','TEACHER','PLATFORM_ADMIN')")
    @Transactional(readOnly = true)
    public List<NotificationMessage> list() {
        return messages.findByTenantIdOrderByCreatedAtDesc(TenantContext.require());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PRINCIPAL','TEACHER','PLATFORM_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public NotificationMessage send(@Valid @RequestBody SendNotificationRequest req) {
        access.require(req.schoolId());
        return messages.save(new NotificationMessage(UUID.randomUUID(), TenantContext.require(),
                req.schoolId(), req.channel(), req.recipient(), req.subject(), req.body()));
    }
}
