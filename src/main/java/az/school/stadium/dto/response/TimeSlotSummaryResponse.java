package az.school.stadium.dto.response;

import az.school.stadium.model.TimeSlot;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimeSlotSummaryResponse {

    private TimeSlot slot;
    private String label;
    private boolean available;
    private String slotStatus;
    private String slotStatusLabel;
    private String studentFirstName;
    private String studentLastName;
    private String studentGrade;
}
