package az.school.stadium.service;

import az.school.stadium.dto.request.AdminLoginRequest;
import az.school.stadium.dto.response.AdminLoginResponse;

import java.util.Optional;

public interface AdminAuthService {

    AdminLoginResponse login(AdminLoginRequest request);

    boolean isValidToken(String token);

    Optional<String> getUsernameByToken(String token);

    void logout(String token);
}
