package az.school.stadium.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Getter
@RequiredArgsConstructor
public enum ReservationStatus {
    PENDING("Təsdiq gözləyir"),
    APPROVED("Təsdiqlənib"),
    CANCEL_REQUESTED("Ləğv gözləyir"),
    REJECTED("Rədd edilib"),
    CANCELLED("Ləğv edilib");

    public static final List<ReservationStatus> ACTIVE_STATUSES = List.of(
            PENDING, APPROVED, CANCEL_REQUESTED
    );

    public static final List<ReservationStatus> CANCELLABLE_STATUSES = List.of(
            PENDING, APPROVED
    );

    private final String labelAz;

    public boolean isActive() {
        return this == PENDING || this == APPROVED || this == CANCEL_REQUESTED;
    }
}
