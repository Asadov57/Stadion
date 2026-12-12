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
            throw new UnauthorizedException("Admin panelinə giriş üçün təsdiqləmə tələb olunur.");
        }

        String token = authHeader.substring(BEARER_PREFIX.length()).trim();
        String username = adminAuthService.getUsernameByToken(token)
                .orElseThrow(() -> new UnauthorizedException("Admin sessiyası etibarsızdır və ya vaxtı bitib. Yenidən daxil olun."));

        request.setAttribute(ADMIN_TOKEN_ATTRIBUTE, token);
        request.setAttribute(ADMIN_USERNAME_ATTRIBUTE, username);
        return true;
    }
}
