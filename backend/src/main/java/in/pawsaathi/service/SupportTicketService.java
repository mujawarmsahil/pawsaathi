package in.pawsaathi.service;

import in.pawsaathi.model.CreateSupportTicketRequest;
import in.pawsaathi.model.SupportTicketResponse;
import in.pawsaathi.entity.SupportTicketStatus;

import java.util.List;

public interface SupportTicketService {
    SupportTicketResponse create(long customerId, CreateSupportTicketRequest request);

    List<SupportTicketResponse> list(long userId, boolean admin);

    SupportTicketResponse updateStatus(long adminId, long ticketId, SupportTicketStatus status);
}
