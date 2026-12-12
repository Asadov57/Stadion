package az.school.stadium.dto.request;

import az.school.stadium.model.StadiumStatus;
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
public class StadiumStatusUpdateRequest {

    @NotNull(message = "Stadion statusu seçilməlidir")
    private StadiumStatus status;

    @Size(max = 255, message = "Status qeydi maksimum 255 simvol ola bilər")
    private String statusNote;
}
