package in.pawsaathi.service;

import in.pawsaathi.model.CaretakerDetailResponse;
import in.pawsaathi.model.CaretakerProfileRequest;
import in.pawsaathi.model.CaretakerProfileResponse;
import in.pawsaathi.model.CaretakerSummaryResponse;

import java.util.List;

public interface CaretakerService {
    List<CaretakerSummaryResponse> searchApproved(Long serviceId, String area, String searchText);

    CaretakerDetailResponse getApproved(long caretakerId);

    CaretakerProfileResponse profile(long userId);

    CaretakerProfileResponse saveProfile(long userId, CaretakerProfileRequest request);

    int saveServices(long userId, List<Long> serviceIds);
}
