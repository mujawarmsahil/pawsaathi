package in.pawsaathi.service;

import in.pawsaathi.model.AdminCustomerResponse;
import in.pawsaathi.model.AdminCustomerStatusResponse;

import java.util.List;

public interface AdminCustomerService {
    List<AdminCustomerResponse> customers();

    AdminCustomerResponse customerDetail(long customerId);

    AdminCustomerStatusResponse updateStatus(long adminId, long customerId, String status);
}
