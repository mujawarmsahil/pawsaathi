package in.pawsaathi.model;

public record AuthUserResponse(
        long id, String name, String email, String role, boolean mustChangePassword) {}
