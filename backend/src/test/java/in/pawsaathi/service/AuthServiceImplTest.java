package in.pawsaathi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.pawsaathi.config.AppProperties;
import in.pawsaathi.entity.AppUser;
import in.pawsaathi.entity.AuditLog;
import in.pawsaathi.entity.RefreshToken;
import in.pawsaathi.entity.RoleEntity;
import in.pawsaathi.exception.UnauthorizedException;
import in.pawsaathi.repository.AuditLogRepository;
import in.pawsaathi.repository.CaretakerProfileRepository;
import in.pawsaathi.repository.RefreshTokenRepository;
import in.pawsaathi.repository.RoleRepository;
import in.pawsaathi.repository.UserRepository;
import in.pawsaathi.security.JwtService;
import in.pawsaathi.validation.PasswordPolicy;
import in.pawsaathi.validation.PublicRegistrationRolePolicy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {
    @Mock UserRepository users;
    @Mock RoleRepository roles;
    @Mock RefreshTokenRepository refreshTokens;
    @Mock CaretakerProfileRepository caretakers;
    @Mock AuditLogRepository auditLogs;
    @Mock PasswordEncoder passwords;

    private final PasswordPolicy passwordPolicy = new PasswordPolicy();
    private final PublicRegistrationRolePolicy registrationRoles =
            new PublicRegistrationRolePolicy();
    private final JwtService jwt =
            new JwtService(
                    new AppProperties(
                            new AppProperties.Cors("http://localhost:5173"),
                            new AppProperties.Jwt(
                                    "test-secret-at-least-32-bytes-long-for-hmac", 15, 30),
                            new AppProperties.Security(false)));
    private final AppProperties properties =
            new AppProperties(
                    new AppProperties.Cors("http://localhost:5173"),
                    new AppProperties.Jwt("test-secret-at-least-32-bytes-long-for-hmac", 15, 30),
                    new AppProperties.Security(false));

    private AuthServiceImpl service() {
        return new AuthServiceImpl(
                users,
                roles,
                refreshTokens,
                caretakers,
                auditLogs,
                jwt,
                passwords,
                passwordPolicy,
                registrationRoles,
                properties);
    }

    @Test
    void refreshRotatesTheTokenAndKeepsTheSameSessionFamily() {
        String rawToken = "original-raw-refresh-token";
        AppUser user = customer();
        RefreshToken stored =
                RefreshToken.rotate(
                        user, hash(rawToken), Instant.now().plusSeconds(3600), "family-123");
        when(refreshTokens.findLockedByTokenHash(hash(rawToken))).thenReturn(Optional.of(stored));

        service().refresh(rawToken, null);

        assertTrue(stored.isRevoked());
        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokens).save(captor.capture());
        assertEquals("family-123", captor.getValue().getFamilyId());
        verify(refreshTokens, never()).revokeAllForFamily(anyString(), any());
    }

    @Test
    void refreshingAnAlreadyRotatedTokenRevokesTheWholeFamilyAndFailsClosed() {
        String rawToken = "replayed-raw-refresh-token";
        AppUser user = customer();
        RefreshToken stored =
                RefreshToken.rotate(
                        user, hash(rawToken), Instant.now().plusSeconds(3600), "family-456");
        stored.revoke(Instant.now().minusSeconds(60));
        when(refreshTokens.findLockedByTokenHash(hash(rawToken))).thenReturn(Optional.of(stored));

        assertThrows(UnauthorizedException.class, () -> service().refresh(rawToken, null));

        verify(refreshTokens).revokeAllForFamily(eq("family-456"), any(Instant.class));
        verify(auditLogs).save(any(AuditLog.class));
        verify(refreshTokens, never()).save(any());
    }

    private static AppUser customer() {
        RoleEntity role = new RoleEntity();
        role.setName("CUSTOMER");
        AppUser user = new AppUser();
        user.setId(42L);
        user.setName("Riya Deshmukh");
        user.setEmail("riya@example.test");
        user.setRole(role);
        user.setStatus("ACTIVE");
        return user;
    }

    private static String hash(String token) {
        try {
            return HexFormat.of()
                    .formatHex(
                            MessageDigest.getInstance("SHA-256")
                                    .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }
}
