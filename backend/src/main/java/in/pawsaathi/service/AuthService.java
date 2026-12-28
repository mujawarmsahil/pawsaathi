package in.pawsaathi.service;

import in.pawsaathi.model.AuthUserResponse;
import in.pawsaathi.model.LoginRequest;
import in.pawsaathi.model.PasswordChangeRequest;
import in.pawsaathi.model.RegisterRequest;

public interface AuthService {
    AuthRegistrationResult register(RegisterRequest request);

    AuthSession login(LoginRequest request);

    AuthSession refresh(String cookieToken, String bodyToken);

    void logout(String cookieToken, String bodyToken);

    void logoutAll(long userId);

    AuthUserResponse me(long userId);

    void changePassword(long userId, PasswordChangeRequest request);
}
