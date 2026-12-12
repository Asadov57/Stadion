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

    @NotNull(message = "Please choose a stadium status")
    private StadiumStatus status;

    @Size(max = 255, message = "Note can be at most 255 characters")
    private String statusNote;
}
