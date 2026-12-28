package in.pawsaathi.controller;

import in.pawsaathi.model.AdminBookingSummaryResponse;
import in.pawsaathi.model.AdminCaretakerDetailResponse;
import in.pawsaathi.model.AdminCustomerResponse;
import in.pawsaathi.model.AdminCustomerStatusRequest;
import in.pawsaathi.model.AdminCustomerStatusResponse;
import in.pawsaathi.model.AdminDecisionRequest;
import in.pawsaathi.model.AdminDecisionResponse;
import in.pawsaathi.model.AdminOverviewResponse;
import in.pawsaathi.model.CaretakerCandidateResponse;
import in.pawsaathi.model.RefundResponse;
import in.pawsaathi.security.CurrentUserProvider;
import in.pawsaathi.service.AdminCustomerService;
import in.pawsaathi.service.AdminService;
import in.pawsaathi.service.RefundService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AdminService admins;
    private final AdminCustomerService customers;
    private final RefundService refunds;
    private final CurrentUserProvider currentUser;

    public AdminController(
            AdminService admins,
            AdminCustomerService customers,
            RefundService refunds,
            CurrentUserProvider currentUser) {
        this.admins = admins;
        this.customers = customers;
        this.refunds = refunds;
        this.currentUser = currentUser;
    }

    @GetMapping("/overview")
    public AdminOverviewResponse overview() {
        return admins.overview();
    }

    @GetMapping("/customers")
    public List<AdminCustomerResponse> customers() {
        return customers.customers();
    }

    @GetMapping("/customers/{id}")
    public AdminCustomerResponse customer(@PathVariable long id) {
        return customers.customerDetail(id);
    }

    @PatchMapping("/customers/{id}")
    public AdminCustomerStatusResponse updateCustomerStatus(
            @PathVariable long id, @Valid @RequestBody AdminCustomerStatusRequest request) {
        return customers.updateStatus(currentUser.require().id(), id, request.status());
    }

    @GetMapping("/customers/{id}/bookings")
    public List<AdminBookingSummaryResponse> customerBookings(@PathVariable long id) {
        return admins.customerBookings(id);
    }

    @GetMapping("/caretakers")
    public List<CaretakerCandidateResponse> caretakers() {
        return admins.caretakers();
    }

    @GetMapping("/caretakers/{id}")
    public AdminCaretakerDetailResponse caretaker(@PathVariable long id) {
        return admins.caretakerDetail(id);
    }

    @PatchMapping("/caretakers/{id}")
    public AdminDecisionResponse reviewCaretaker(
            @PathVariable long id, @Valid @RequestBody AdminDecisionRequest request) {
        return admins.reviewCaretaker(currentUser.require().id(), id, request.status());
    }

    @GetMapping("/refunds")
    public List<RefundResponse> unresolvedRefunds() {
        return refunds.listUnresolved();
    }

    @GetMapping("/refunds/{id}")
    public RefundResponse refund(@PathVariable long id) {
        return refunds.get(id);
    }

    @PostMapping("/refunds/{id}/retry")
    public RefundResponse retryRefund(@PathVariable long id) {
        return refunds.retry(id, currentUser.require().id());
    }
}
