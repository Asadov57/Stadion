package az.school.stadium.config;

import az.school.stadium.exception.UnauthorizedException;
import az.school.stadium.service.AdminAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class AdminAuthInterceptor implements HandlerInterceptor {

    public static final String BEARER_PREFIX = "Bearer ";
    public static final String ADMIN_TOKEN_ATTRIBUTE = "adminToken";
    public static final String ADMIN_USERNAME_ATTRIBUTE = "adminUsername";

    private final AdminAuthService adminAuthService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            throw new UnauthorizedException("Please log in to open the admin panel.");
        }

        String token = authHeader.substring(BEARER_PREFIX.length()).trim();
        String username = adminAuthService.getUsernameByToken(token)
                .orElseThrow(() -> new UnauthorizedException("Your admin session has ended. Please log in again."));

        request.setAttribute(ADMIN_TOKEN_ATTRIBUTE, token);
        request.setAttribute(ADMIN_USERNAME_ATTRIBUTE, username);
        return true;
    }
}
