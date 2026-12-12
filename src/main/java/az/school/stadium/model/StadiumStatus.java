package az.school.stadium.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum StadiumStatus {
    OPEN("Open", "The stadium is open for booking and playing."),
    MAINTENANCE("Under Maintenance", "The stadium is closed right now for repair work."),
    CLOSED("Closed", "The stadium is closed. New bookings are not open.");

    private final String label;
    private final String defaultDescription;
}
