package az.school.stadium.controller;

import az.school.stadium.config.AdminAuthInterceptor;
import az.school.stadium.dto.request.AdminLoginRequest;
import az.school.stadium.dto.response.AdminLoginResponse;
import az.school.stadium.dto.response.ApiMessageResponse;
import az.school.stadium.service.AdminAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    @PostMapping("/login")
    public ResponseEntity<AdminLoginResponse> login(@Valid @RequestBody AdminLoginRequest request) {
        return ResponseEntity.ok(adminAuthService.login(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiMessageResponse> logout(HttpServletRequest request) {
        String token = (String) request.getAttribute(AdminAuthInterceptor.ADMIN_TOKEN_ATTRIBUTE);
        adminAuthService.logout(token);
        return ResponseEntity.ok(ApiMessageResponse.builder()
                .message("Admin sessiyasından uğurla çıxış edildi.")
                .timestamp(LocalDateTime.now())
                .build());
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> currentAdmin(HttpServletRequest request) {
        String username = (String) request.getAttribute(AdminAuthInterceptor.ADMIN_USERNAME_ATTRIBUTE);
        return ResponseEntity.ok(Map.of(
                "authenticated", true,
                "username", username
        ));
    }
}
