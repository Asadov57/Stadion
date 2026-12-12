package az.school.stadium.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlockStudentRequest {

    @NotBlank(message = "Bloklanacaq e-poçt ünvanı məcburidir")
    @Email(message = "Düzgün e-poçt ünvanı daxil edin")
    @Size(max = 120, message = "E-poçt ünvanı maksimum 120 simvol ola bilər")
    private String email;

    @Size(max = 120, message = "Ad və soyad maksimum 120 simvol ola bilər")
    private String fullName;

    @Size(max = 300, message = "Səbəb maksimum 300 simvol ola bilər")
    private String reason;
}
