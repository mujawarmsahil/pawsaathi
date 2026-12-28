package in.pawsaathi.model;

import in.pawsaathi.entity.SupportTicketStatus;

import jakarta.validation.constraints.NotNull;

public record UpdateSupportTicketRequest(@NotNull SupportTicketStatus status) {}
