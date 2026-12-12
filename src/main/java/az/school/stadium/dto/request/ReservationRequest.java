package az.school.stadium.dto.request;

import az.school.stadium.model.TimeSlot;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationRequest {

    @NotNull(message = "Saat aralığı seçilməlidir")
    private TimeSlot timeSlot;

    @NotBlank(message = "Ad sahəsi məcburidir")
    @Size(min = 2, max = 60, message = "Ad 2 ilə 60 simvol arasında olmalıdır")
    private String firstName;

    @NotBlank(message = "Soyad sahəsi məcburidir")
    @Size(min = 2, max = 60, message = "Soyad 2 ilə 60 simvol arasında olmalıdır")
    private String lastName;

    @NotBlank(message = "Məktəb Gmail ünvanı məcburidir")
    @Email(message = "Düzgün e-poçt ünvanı daxil edin")
    @Size(max = 120, message = "E-poçt ünvanı maksimum 120 simvol ola bilər")
    private String email;

    @NotBlank(message = "Sinif sahəsi məcburidir")
    @Size(min = 1, max = 20, message = "Sinif 1 ilə 20 simvol arasında olmalıdır")
    private String grade;
}
