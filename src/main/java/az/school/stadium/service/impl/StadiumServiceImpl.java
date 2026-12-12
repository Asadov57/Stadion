package az.school.stadium.service.impl;

import az.school.stadium.config.StadiumProperties;
import az.school.stadium.dto.request.StadiumStatusUpdateRequest;
import az.school.stadium.dto.response.StadiumSummaryResponse;
import az.school.stadium.dto.response.TimeSlotSummaryResponse;
import az.school.stadium.model.Reservation;
import az.school.stadium.model.ReservationStatus;
import az.school.stadium.model.StadiumConfig;
import az.school.stadium.model.StadiumStatus;
import az.school.stadium.model.TimeSlot;
import az.school.stadium.repository.ReservationRepository;
import az.school.stadium.repository.StadiumConfigRepository;
import az.school.stadium.service.StadiumService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StadiumServiceImpl implements StadiumService {

    private final StadiumConfigRepository stadiumConfigRepository;
    private final ReservationRepository reservationRepository;
    private final StadiumProperties stadiumProperties;

    @Override
    @Transactional(readOnly = true)
    public StadiumSummaryResponse getStadiumSummary() {
        StadiumConfig config = stadiumConfigRepository.findById(StadiumConfig.SINGLETON_ID)
                .orElseGet(() -> StadiumConfig.builder()
                        .id(StadiumConfig.SINGLETON_ID)
                        .status(StadiumStatus.OPEN)
                        .updatedAt(LocalDateTime.now())
                        .build());

        return buildSummary(config);
    }

    @Override
    @Transactional
    public StadiumSummaryResponse updateStadiumStatus(StadiumStatusUpdateRequest request) {
        StadiumConfig config = stadiumConfigRepository.findByIdForUpdate(StadiumConfig.SINGLETON_ID)
                .orElseGet(() -> StadiumConfig.builder()
                        .id(StadiumConfig.SINGLETON_ID)
                        .status(StadiumStatus.OPEN)
                        .build());

        config.setStatus(request.getStatus());
        String normalizedNote = request.getStatusNote() == null ? null : request.getStatusNote().trim();
        config.setStatusNote(normalizedNote == null || normalizedNote.isEmpty() ? null : normalizedNote);
        config.setUpdatedAt(LocalDateTime.now());

        StadiumConfig saved = stadiumConfigRepository.save(config);
        return buildSummary(saved);
    }

    private StadiumSummaryResponse buildSummary(StadiumConfig config) {
        List<Reservation> activeReservations =
                reservationRepository.findByStatusInOrderByTimeSlotAsc(ReservationStatus.ACTIVE_STATUSES);

        Map<TimeSlot, Reservation> slotMap = new EnumMap<>(TimeSlot.class);
        for (Reservation r : activeReservations) {
            slotMap.putIfAbsent(r.getTimeSlot(), r);
        }

        boolean stadiumOpen = config.getStatus() == StadiumStatus.OPEN;
        int availableCount = 0;
        int pendingCount = 0;
        int approvedCount = 0;
        int cancelRequestedCount = 0;

        List<TimeSlotSummaryResponse> slots = new ArrayList<>(TimeSlot.values().length);
        for (TimeSlot slot : TimeSlot.values()) {
            Reservation existing = slotMap.get(slot);
            if (existing == null) {
                availableCount++;
                slots.add(TimeSlotSummaryResponse.builder()
                        .slot(slot)
                        .label(slot.getLabel())
                        .available(stadiumOpen)
                        .slotStatus("AVAILABLE")
                        .slotStatusLabel("Boşdur")
                        .build());
            } else {
                if (existing.getStatus() == ReservationStatus.PENDING) {
                    pendingCount++;
                } else if (existing.getStatus() == ReservationStatus.APPROVED) {
                    approvedCount++;
                } else if (existing.getStatus() == ReservationStatus.CANCEL_REQUESTED) {
                    cancelRequestedCount++;
                }

                String publicLabel = existing.getStatus() == ReservationStatus.APPROVED
                        ? "Rezerv olunub"
                        : existing.getStatus().getLabelAz();

                slots.add(TimeSlotSummaryResponse.builder()
                        .slot(slot)
                        .label(slot.getLabel())
                        .available(false)
                        .slotStatus(existing.getStatus().name())
                        .slotStatusLabel(publicLabel)
                        .studentFirstName(existing.getFirstName())
                        .studentLastName(existing.getLastName())
                        .studentGrade(existing.getGrade())
                        .build());
            }
        }

        return StadiumSummaryResponse.builder()
                .status(config.getStatus())
                .statusLabel(config.getStatus().getLabelAz())
                .statusDescription(config.getStatus().getDefaultDescriptionAz())
                .statusNote(config.getStatusNote())
                .totalSlots(TimeSlot.values().length)
                .availableSlots(availableCount)
                .pendingSlots(pendingCount)
                .approvedSlots(approvedCount)
                .cancelRequestedSlots(cancelRequestedCount)
                .registrationOpen(stadiumOpen && availableCount > 0)
                .allowedEmailDomains(stadiumProperties.getAllowedEmailDomains())
                .updatedAt(config.getUpdatedAt())
                .slots(slots)
                .build();
    }
}
