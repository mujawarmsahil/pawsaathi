package in.pawsaathi.model;

import in.pawsaathi.entity.SupportTicketStatus;

import java.time.Instant;

public record SupportTicketResponse(
        long id,
        String subject,
        String description,
        SupportTicketStatus status,
        String priority,
        Long bookingId,
        String customer,
        Instant createdAt) {}
