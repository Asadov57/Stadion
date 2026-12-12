package az.school.stadium.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TimeSlot {
    SLOT_09_10("09:00 - 10:00", 9, 10),
    SLOT_10_11("10:00 - 11:00", 10, 11),
    SLOT_11_12("11:00 - 12:00", 11, 12),
    SLOT_12_13("12:00 - 13:00", 12, 13),
    SLOT_13_14("13:00 - 14:00", 13, 14),
    SLOT_14_15("14:00 - 15:00", 14, 15),
    SLOT_15_16("15:00 - 16:00", 15, 16),
    SLOT_16_17("16:00 - 17:00", 16, 17);

    private final String label;
    private final int startHour;
    private final int endHour;
}
