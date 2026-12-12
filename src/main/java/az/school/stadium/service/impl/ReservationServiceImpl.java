package az.school.stadium.service.impl;

import az.school.stadium.dto.request.CancelRequestDto;
import az.school.stadium.dto.request.ReservationRequest;
import az.school.stadium.dto.response.AdminSlotSummaryResponse;
import az.school.stadium.dto.response.ReservationResponse;
import az.school.stadium.exception.DuplicateReservationException;
import az.school.stadium.exception.InvalidOperationException;
import az.school.stadium.exception.ResourceNotFoundException;
import az.school.stadium.exception.SlotAlreadyTakenException;
import az.school.stadium.exception.StadiumUnavailableException;
import az.school.stadium.exception.StudentBlockedException;
import az.school.stadium.model.BlockedStudent;
import az.school.stadium.model.Reservation;
import az.school.stadium.model.ReservationStatus;
import az.school.stadium.model.StadiumConfig;
import az.school.stadium.model.StadiumStatus;
import az.school.stadium.model.TimeSlot;
import az.school.stadium.repository.BlockedStudentRepository;
import az.school.stadium.repository.ReservationRepository;
import az.school.stadium.repository.StadiumConfigRepository;
import az.school.stadium.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private static final Locale AZ_LOCALE = Locale.forLanguageTag("az");

    private final ReservationRepository reservationRepository;
    private final StadiumConfigRepository stadiumConfigRepository;
    private final BlockedStudentRepository blockedStudentRepository;
    private final SchoolEmailValidator schoolEmailValidator;

    @Override
    @Transactional
    public ReservationResponse createReservation(ReservationRequest request) {
        StadiumConfig config = lockStadiumConfig();

        if (config.getStatus() != StadiumStatus.OPEN) {
            String message = "Stadion hazırda \"" + config.getStatus().getLabelAz() + "\" statusundadır və rezervasiya aktiv deyil.";
            if (config.getStatusNote() != null && !config.getStatusNote().isBlank()) {
                message += " Qeyd: " + config.getStatusNote();
            }
            throw new StadiumUnavailableException(message);
        }

        String normalizedEmail = schoolEmailValidator.validateAndNormalize(request.getEmail());

        if (blockedStudentRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new StudentBlockedException(
                    "Bu e-poçt ünvanı admin tərəfindən bloklanıb. Yeni rezervasiya edə bilməzsiniz."
            );
        }

        // Unikal qayda: eyni şagird digər saat üçün ikinci rezervasiya etdikdə avtomatik rədd olunur
        Optional<Reservation> existingForStudent = reservationRepository.findFirstByEmailIgnoreCaseAndStatusIn(
                normalizedEmail,
                ReservationStatus.ACTIVE_STATUSES
        );
        if (existingForStudent.isPresent()) {
            Reservation existing = existingForStudent.get();
            throw new DuplicateReservationException(
                    "Siz artıq " + existing.getTimeSlot().getLabel()
                            + " saatı üçün qeydiyyatdan keçmisiniz (" + existing.getStatus().getLabelAz()
                            + "). Eyni şagird başqa saat üçün ikinci rezervasiya edə bilməz — sorğunuz avtomatik rədd edildi."
            );
        }

        // Hər 1 saatlıq intervalda yalnız 1 şagird qeydiyyatdan keçə bilər
        if (reservationRepository.existsByTimeSlotAndStatusIn(request.getTimeSlot(), ReservationStatus.ACTIVE_STATUSES)) {
            throw new SlotAlreadyTakenException(
                    request.getTimeSlot().getLabel() + " saat aralığı artıq tutulub. Zəhmət olmasa başqa boş saat seçin."
            );
        }

        String normalizedFirstName = normalizeText(request.getFirstName());
        String normalizedLastName = normalizeText(request.getLastName());
        String normalizedGrade = normalizeText(request.getGrade()).toUpperCase(AZ_LOCALE);

        Reservation reservation = Reservation.builder()
                .timeSlot(request.getTimeSlot())
                .firstName(normalizedFirstName)
                .lastName(normalizedLastName)
                .email(normalizedEmail)
                .grade(normalizedGrade)
                .status(ReservationStatus.PENDING)
                .registeredAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Reservation saved = reservationRepository.save(reservation);
        return toResponse(saved, false);
    }

    @Override
    @Transactional
    public ReservationResponse requestCancellation(CancelRequestDto request) {
        lockStadiumConfig();

        String normalizedEmail = schoolEmailValidator.validateAndNormalize(request.getEmail());
        String firstName = normalizeText(request.getFirstName());
        String lastName = normalizeText(request.getLastName());
        String reason = normalizeText(request.getReason());

        Reservation reservation = reservationRepository.findFirstByEmailIgnoreCaseAndStatusIn(
                normalizedEmail,
                ReservationStatus.ACTIVE_STATUSES
        ).orElseThrow(() -> new ResourceNotFoundException(
                "Bu e-poçt ünvanı ilə aktiv rezervasiya tapılmadı."
        ));

        if (reservation.getStatus() == ReservationStatus.CANCEL_REQUESTED) {
            throw new InvalidOperationException(
                    "Sizin ləğv müraciətiniz artıq adminə göndərilib və müəllim təsdiqi gözləyir."
            );
        }

        boolean firstMatches = reservation.getFirstName().equalsIgnoreCase(firstName);
        boolean lastMatches = reservation.getLastName().equalsIgnoreCase(lastName);
        if (!firstMatches || !lastMatches) {
            throw new InvalidOperationException(
                    "Daxil edilən ad və soyad bu e-poçt ünvanına aid rezervasiya ilə uyğun gəlmir."
            );
        }

        reservation.setStatusBeforeCancel(reservation.getStatus());
        reservation.setStatus(ReservationStatus.CANCEL_REQUESTED);
        reservation.setCancelReason(reason);
        reservation.setCancelRequesterName(firstName + " " + lastName);
        reservation.setCancelRequestedAt(LocalDateTime.now());

        Reservation saved = reservationRepository.save(reservation);
        boolean isBlocked = blockedStudentRepository.existsByEmailIgnoreCase(normalizedEmail);
        return toResponse(saved, isBlocked);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminSlotSummaryResponse> getAdminSchedule() {
        List<Reservation> activeReservations =
                reservationRepository.findByStatusInOrderByTimeSlotAsc(ReservationStatus.ACTIVE_STATUSES);

        Map<TimeSlot, Reservation> slotMap = new EnumMap<>(TimeSlot.class);
        for (Reservation r : activeReservations) {
            slotMap.putIfAbsent(r.getTimeSlot(), r);
        }

        Set<String> blockedEmails = getBlockedEmailSet();

        List<AdminSlotSummaryResponse> schedule = new ArrayList<>(TimeSlot.values().length);
        for (TimeSlot slot : TimeSlot.values()) {
            Reservation r = slotMap.get(slot);
            if (r == null) {
                schedule.add(AdminSlotSummaryResponse.builder()
                        .slot(slot)
                        .label(slot.getLabel())
                        .available(true)
                        .statusLabel("Boşdur")
                        .build());
            } else {
                schedule.add(AdminSlotSummaryResponse.builder()
                        .slot(slot)
                        .label(slot.getLabel())
                        .available(false)
                        .reservationId(r.getId())
                        .reservationStatus(r.getStatus())
                        .statusLabel(r.getStatus().getLabelAz())
                        .firstName(r.getFirstName())
                        .lastName(r.getLastName())
                        .fullName(r.getFirstName() + " " + r.getLastName())
                        .email(r.getEmail())
                        .grade(r.getGrade())
                        .cancelReason(r.getCancelReason())
                        .cancelRequesterName(r.getCancelRequesterName())
                        .registeredAt(r.getRegisteredAt())
                        .cancelRequestedAt(r.getCancelRequestedAt())
                        .blocked(blockedEmails.contains(r.getEmail().toLowerCase(Locale.ROOT)))
                        .build());
            }
        }
        return schedule;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> getAllReservations() {
        Set<String> blockedEmails = getBlockedEmailSet();
        return reservationRepository.findAllByOrderByRegisteredAtDesc()
                .stream()
                .map(r -> toResponse(r, blockedEmails.contains(r.getEmail().toLowerCase(Locale.ROOT))))
                .toList();
    }

    @Override
    @Transactional
    public ReservationResponse approveReservation(Long id) {
        lockStadiumConfig();
        Reservation reservation = getByIdOrThrow(id);

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new InvalidOperationException("Yalnız təsdiq gözləyən rezervasiya təsdiqlənə bilər.");
        }

        reservation.setStatus(ReservationStatus.APPROVED);
        Reservation saved = reservationRepository.save(reservation);
        return toResponse(saved, blockedStudentRepository.existsByEmailIgnoreCase(saved.getEmail()));
    }

    @Override
    @Transactional
    public ReservationResponse rejectReservation(Long id) {
        lockStadiumConfig();
        Reservation reservation = getByIdOrThrow(id);

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new InvalidOperationException("Yalnız təsdiq gözləyən rezervasiya rədd edilə bilər.");
        }

        reservation.setStatus(ReservationStatus.REJECTED);
        Reservation saved = reservationRepository.save(reservation);
        return toResponse(saved, blockedStudentRepository.existsByEmailIgnoreCase(saved.getEmail()));
    }

    @Override
    @Transactional
    public ReservationResponse approveCancellation(Long id) {
        lockStadiumConfig();
        Reservation reservation = getByIdOrThrow(id);

        if (reservation.getStatus() != ReservationStatus.CANCEL_REQUESTED) {
            throw new InvalidOperationException("Bu rezervasiya üçün aktiv ləğv müraciəti yoxdur.");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation saved = reservationRepository.save(reservation);
        return toResponse(saved, blockedStudentRepository.existsByEmailIgnoreCase(saved.getEmail()));
    }

    @Override
    @Transactional
    public ReservationResponse rejectCancellation(Long id) {
        lockStadiumConfig();
        Reservation reservation = getByIdOrThrow(id);

        if (reservation.getStatus() != ReservationStatus.CANCEL_REQUESTED) {
            throw new InvalidOperationException("Bu rezervasiya üçün aktiv ləğv müraciəti yoxdur.");
        }

        ReservationStatus restored = reservation.getStatusBeforeCancel() != null
                ? reservation.getStatusBeforeCancel()
                : ReservationStatus.APPROVED;
        reservation.setStatus(restored);
        reservation.setStatusBeforeCancel(null);
        reservation.setCancelReason(null);
        reservation.setCancelRequesterName(null);
        reservation.setCancelRequestedAt(null);

        Reservation saved = reservationRepository.save(reservation);
        return toResponse(saved, blockedStudentRepository.existsByEmailIgnoreCase(saved.getEmail()));
    }

    @Override
    @Transactional
    public void deleteReservation(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Silinmək istənən rezervasiya tapılmadı (ID: " + id + ").");
        }
        reservationRepository.deleteById(id);
    }

    @Override
    @Transactional
    public long resetAllReservations() {
        long total = reservationRepository.count();
        reservationRepository.deleteAllInBatch();
        return total;
    }

    private StadiumConfig lockStadiumConfig() {
        return stadiumConfigRepository.findByIdForUpdate(StadiumConfig.SINGLETON_ID)
                .orElseGet(() -> stadiumConfigRepository.saveAndFlush(
                        StadiumConfig.builder()
                                .id(StadiumConfig.SINGLETON_ID)
                                .status(StadiumStatus.OPEN)
                                .updatedAt(LocalDateTime.now())
                                .build()
                ));
    }

    private Reservation getByIdOrThrow(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rezervasiya tapılmadı (ID: " + id + ")."));
    }

    private Set<String> getBlockedEmailSet() {
        return blockedStudentRepository.findAll()
                .stream()
                .map(BlockedStudent::getEmail)
                .map(e -> e.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
    }

    private String normalizeText(String raw) {
        return raw.trim().replaceAll("\\s+", " ");
    }

    private ReservationResponse toResponse(Reservation r, boolean blocked) {
        return ReservationResponse.builder()
                .id(r.getId())
                .timeSlot(r.getTimeSlot())
                .timeSlotLabel(r.getTimeSlot().getLabel())
                .firstName(r.getFirstName())
                .lastName(r.getLastName())
                .fullName(r.getFirstName() + " " + r.getLastName())
                .email(r.getEmail())
                .grade(r.getGrade())
                .status(r.getStatus())
                .statusLabel(r.getStatus().getLabelAz())
                .cancelReason(r.getCancelReason())
                .cancelRequesterName(r.getCancelRequesterName())
                .cancelRequestedAt(r.getCancelRequestedAt())
                .registeredAt(r.getRegisteredAt())
                .updatedAt(r.getUpdatedAt())
                .blocked(blocked)
                .build();
    }
}
