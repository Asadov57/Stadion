package az.school.stadium.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlockedStudentResponse {

    private Long id;
    private String email;
    private String fullName;
    private String reason;
    private LocalDateTime blockedAt;
}
