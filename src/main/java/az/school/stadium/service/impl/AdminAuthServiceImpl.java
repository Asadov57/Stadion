package az.school.stadium.service.impl;

import az.school.stadium.config.AdminProperties;
import az.school.stadium.dto.request.AdminLoginRequest;
import az.school.stadium.dto.response.AdminLoginResponse;
import az.school.stadium.exception.UnauthorizedException;
import az.school.stadium.service.AdminAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class AdminAuthServiceImpl implements AdminAuthService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final AdminProperties adminProperties;
    private final Map<String, AdminSession> activeSessions = new ConcurrentHashMap<>();

    @Override
    public AdminLoginResponse login(AdminLoginRequest request) {
        if (adminProperties.getUsername() == null || adminProperties.getUsername().isBlank()
                || adminProperties.getPassword() == null || adminProperties.getPassword().isBlank()) {
            throw new UnauthorizedException("Admin giriş məlumatları konfiqurasiya edilməyib.");
        }

        String providedUsername = request.getUsername() == null ? "" : request.getUsername().trim();
        String providedPassword = request.getPassword() == null ? "" : request.getPassword();

        boolean usernameMatches = constantTimeEquals(providedUsername, adminProperties.getUsername());
        boolean passwordMatches = constantTimeEquals(providedPassword, adminProperties.getPassword());

        if (!usernameMatches || !passwordMatches) {
            throw new UnauthorizedException("İstifadəçi adı və ya şifrə yanlışdır.");
        }

        cleanupExpiredSessions();

        String token = generateSecureToken();
        long expirationMinutes = Math.max(5, adminProperties.getSession().getExpirationMinutes());
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(expirationMinutes);

        activeSessions.put(token, new AdminSession(adminProperties.getUsername(), expiresAt));

        return AdminLoginResponse.builder()
                .token(token)
                .username(adminProperties.getUsername())
                .expiresAt(expiresAt)
                .message("Admin panelinə uğurla daxil oldunuz.")
                .build();
    }

    @Override
    public boolean isValidToken(String token) {
        return getUsernameByToken(token).isPresent();
    }

    @Override
    public Optional<String> getUsernameByToken(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        AdminSession session = activeSessions.get(token);
        if (session == null) {
            return Optional.empty();
        }
        if (session.expiresAt().isBefore(LocalDateTime.now())) {
            activeSessions.remove(token);
            return Optional.empty();
        }
        return Optional.of(session.username());
    }

    @Override
    public void logout(String token) {
        if (token != null && !token.isBlank()) {
            activeSessions.remove(token);
        }
    }

    private void cleanupExpiredSessions() {
        LocalDateTime now = LocalDateTime.now();
        activeSessions.entrySet().removeIf(entry -> entry.getValue().expiresAt().isBefore(now));
    }

    private String generateSecureToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        return MessageDigest.isEqual(
                a.getBytes(StandardCharsets.UTF_8),
                b.getBytes(StandardCharsets.UTF_8)
        );
    }

    private record AdminSession(String username, LocalDateTime expiresAt) {
    }
}
