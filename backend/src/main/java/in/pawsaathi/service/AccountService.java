package in.pawsaathi.service;

import in.pawsaathi.model.AccountProfileResponse;
import in.pawsaathi.model.UpdateAccountProfileRequest;

public interface AccountService {
    AccountProfileResponse profile(long userId);

    AccountProfileResponse updateProfile(long userId, UpdateAccountProfileRequest request);
}
