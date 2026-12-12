package az.school.stadium.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminLoginRequest {

    @NotBlank(message = "İstifadəçi adı məcburidir")
    private String username;

    @NotBlank(message = "Şifrə məcburidir")
    private String password;
}
