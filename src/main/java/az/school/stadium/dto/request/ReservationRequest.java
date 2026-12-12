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

    @NotNull(message = "Please choose a time slot")
    private TimeSlot timeSlot;

    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 60, message = "First name must be 2 to 60 letters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 60, message = "Last name must be 2 to 60 letters")
    private String lastName;

    @NotBlank(message = "School email is required")
    @Email(message = "Please enter a valid email address")
    @Size(max = 120, message = "Email can be at most 120 characters")
    private String email;

    @NotBlank(message = "Class is required")
    @Size(min = 1, max = 20, message = "Class must be 1 to 20 characters")
    private String grade;
}
