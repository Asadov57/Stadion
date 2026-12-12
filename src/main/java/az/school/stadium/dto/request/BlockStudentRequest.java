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

    @NotBlank(message = "Email to block is required")
    @Email(message = "Please enter a valid email address")
    @Size(max = 120, message = "Email can be at most 120 characters")
    private String email;

    @Size(max = 120, message = "Full name can be at most 120 characters")
    private String fullName;

    @Size(max = 300, message = "Reason can be at most 300 characters")
    private String reason;
}
