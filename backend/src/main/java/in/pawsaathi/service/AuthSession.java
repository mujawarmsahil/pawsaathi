package in.pawsaathi.service;

import in.pawsaathi.model.AuthUserResponse;

public record AuthSession(
        String accessToken, String refreshToken, AuthUserResponse user) {}
