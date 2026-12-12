package az.school.stadium.dto.response;

import az.school.stadium.model.StadiumStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StadiumSummaryResponse {

    private StadiumStatus status;
    private String statusLabel;
    private String statusDescription;
    private String statusNote;
    private int totalSlots;
    private int availableSlots;
    private int pendingSlots;
    private int approvedSlots;
    private int cancelRequestedSlots;
    private boolean registrationOpen;
    private List<String> allowedEmailDomains;
    private LocalDateTime updatedAt;
    private List<TimeSlotSummaryResponse> slots;
}
