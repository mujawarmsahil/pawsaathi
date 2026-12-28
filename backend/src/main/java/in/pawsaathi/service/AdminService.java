package in.pawsaathi.service;

import in.pawsaathi.model.AdminBookingDetailResponse;
import in.pawsaathi.model.AdminBookingSummaryResponse;
import in.pawsaathi.model.AdminCaretakerDetailResponse;
import in.pawsaathi.model.AdminDecisionResponse;
import in.pawsaathi.model.AdminOverviewResponse;
import in.pawsaathi.model.CaretakerCandidateResponse;

import java.util.List;

public interface AdminService {
    AdminOverviewResponse overview();

    List<CaretakerCandidateResponse> caretakers();

    AdminCaretakerDetailResponse caretakerDetail(long caretakerId);

    List<AdminBookingSummaryResponse> bookings();

    List<AdminBookingSummaryResponse> caretakerBookings(long caretakerId);

    List<AdminBookingSummaryResponse> customerBookings(long customerId);

    AdminBookingDetailResponse bookingDetail(long bookingId);

    AdminDecisionResponse reviewCaretaker(long adminId, long caretakerId, String status);
}
