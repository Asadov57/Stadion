package az.school.stadium.service.impl;

import az.school.stadium.dto.request.BlockStudentRequest;
import az.school.stadium.dto.response.BlockedStudentResponse;
import az.school.stadium.exception.InvalidOperationException;
import az.school.stadium.exception.ResourceNotFoundException;
import az.school.stadium.model.BlockedStudent;
import az.school.stadium.model.Reservation;
import az.school.stadium.model.ReservationStatus;
import az.school.stadium.repository.BlockedStudentRepository;
import az.school.stadium.repository.ReservationRepository;
import az.school.stadium.service.BlocklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BlocklistServiceImpl implements BlocklistService {

    private final BlockedStudentRepository blockedStudentRepository;
    private final ReservationRepository reservationRepository;
    private final SchoolEmailValidator schoolEmailValidator;

    @Override
    @Transactional
    public BlockedStudentResponse blockStudent(BlockStudentRequest request) {
        String normalizedEmail = schoolEmailValidator.validateAndNormalize(request.getEmail());

        if (blockedStudentRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new InvalidOperationException("Bu e-poçt ünvanı artıq blok siyahısındadır.");
        }

        // Bloklanan şagirdin aktiv/gözləyən rezervasiyaları varsa, onları ləğv edib saatı boşalt
        List<Reservation> activeReservations = reservationRepository.findByEmailIgnoreCaseAndStatusIn(
                normalizedEmail,
                ReservationStatus.ACTIVE_STATUSES
        );

        String resolvedName = request.getFullName() == null ? null : request.getFullName().trim();
        if ((resolvedName == null || resolvedName.isEmpty()) && !activeReservations.isEmpty()) {
            Reservation first = activeReservations.get(0);
            resolvedName = first.getFirstName() + " " + first.getLastName();
        }

        for (Reservation r : activeReservations) {
            r.setStatus(ReservationStatus.CANCELLED);
            if (r.getCancelReason() == null || r.getCancelReason().isBlank()) {
                r.setCancelReason("Admin tərəfindən bloklandığı üçün ləğv edildi");
            }
            reservationRepository.save(r);
        }

        String normalizedReason = request.getReason() == null ? null : request.getReason().trim();
        BlockedStudent blocked = BlockedStudent.builder()
                .email(normalizedEmail)
                .fullName(resolvedName == null || resolvedName.isEmpty() ? null : resolvedName)
                .reason(normalizedReason == null || normalizedReason.isEmpty() ? null : normalizedReason)
                .blockedAt(LocalDateTime.now())
                .build();

        BlockedStudent saved = blockedStudentRepository.save(blocked);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void unblockStudent(Long id) {
        if (!blockedStudentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Blok siyahısında belə qeyd tapılmadı (ID: " + id + ").");
        }
        blockedStudentRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BlockedStudentResponse> getAllBlockedStudents() {
        return blockedStudentRepository.findAllByOrderByBlockedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private BlockedStudentResponse toResponse(BlockedStudent b) {
        return BlockedStudentResponse.builder()
                .id(b.getId())
                .email(b.getEmail())
                .fullName(b.getFullName())
                .reason(b.getReason())
                .blockedAt(b.getBlockedAt())
                .build();
    }
}
