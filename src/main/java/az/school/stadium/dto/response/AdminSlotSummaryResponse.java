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
public class AdminSlotSummaryResponse {

    private TimeSlot slot;
    private String label;
    private boolean available;
    private Long reservationId;
    private ReservationStatus reservationStatus;
    private String statusLabel;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String grade;
    private String cancelReason;
    private String cancelRequesterName;
    private LocalDateTime registeredAt;
    private LocalDateTime cancelRequestedAt;
    private boolean blocked;
}
