package az.school.stadium.dto.response;

import az.school.stadium.model.ReservationStatus;
import az.school.stadium.model.TimeSlot;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponse {

    private Long id;
    private TimeSlot timeSlot;
    private String timeSlotLabel;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String grade;
    private ReservationStatus status;
    private String statusLabel;
    private String cancelReason;
    private String cancelRequesterName;
    private LocalDateTime cancelRequestedAt;
    private LocalDateTime registeredAt;
    private LocalDateTime updatedAt;
    private boolean blocked;
}
