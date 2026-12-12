package az.school.stadium.controller;

import az.school.stadium.dto.request.BlockStudentRequest;
import az.school.stadium.dto.request.StadiumStatusUpdateRequest;
import az.school.stadium.dto.response.AdminSlotSummaryResponse;
import az.school.stadium.dto.response.ApiMessageResponse;
import az.school.stadium.dto.response.BlockedStudentResponse;
import az.school.stadium.dto.response.ReservationResponse;
import az.school.stadium.dto.response.StadiumSummaryResponse;
import az.school.stadium.service.BlocklistService;
import az.school.stadium.service.ReservationService;
import az.school.stadium.service.StadiumService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminStadiumController {

    private final ReservationService reservationService;
    private final StadiumService stadiumService;
    private final BlocklistService blocklistService;

    @GetMapping("/schedule")
    public ResponseEntity<List<AdminSlotSummaryResponse>> getSchedule() {
        return ResponseEntity.ok(reservationService.getAdminSchedule());
    }

    @GetMapping("/reservations")
    public ResponseEntity<List<ReservationResponse>> getAllReservations() {
        return ResponseEntity.ok(reservationService.getAllReservations());
    }

    @PostMapping("/reservations/{id}/approve")
    public ResponseEntity<ReservationResponse> approve(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.approveReservation(id));
    }

    @PostMapping("/reservations/{id}/reject")
    public ResponseEntity<ReservationResponse> reject(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.rejectReservation(id));
    }

    @PostMapping("/reservations/{id}/cancel/approve")
    public ResponseEntity<ReservationResponse> approveCancel(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.approveCancellation(id));
    }

    @PostMapping("/reservations/{id}/cancel/reject")
    public ResponseEntity<ReservationResponse> rejectCancel(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.rejectCancellation(id));
    }

    @DeleteMapping("/reservations/{id}")
    public ResponseEntity<ApiMessageResponse> deleteReservation(@PathVariable Long id) {
        reservationService.deleteReservation(id);
        return ResponseEntity.ok(message("Booking deleted and time slot is free now.", 1L));
    }

    @DeleteMapping("/reservations")
    public ResponseEntity<ApiMessageResponse> resetAll() {
        long count = reservationService.resetAllReservations();
        return ResponseEntity.ok(message("All bookings were cleared (" + count + " removed).", count));
    }

    @GetMapping("/blocked")
    public ResponseEntity<List<BlockedStudentResponse>> getBlocked() {
        return ResponseEntity.ok(blocklistService.getAllBlockedStudents());
    }

    @PostMapping("/blocked")
    public ResponseEntity<BlockedStudentResponse> block(@Valid @RequestBody BlockStudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(blocklistService.blockStudent(request));
    }

    @DeleteMapping("/blocked/{id}")
    public ResponseEntity<ApiMessageResponse> unblock(@PathVariable Long id) {
        blocklistService.unblockStudent(id);
        return ResponseEntity.ok(message("Student was unblocked.", 1L));
    }

    @PutMapping("/stadium/status")
    public ResponseEntity<StadiumSummaryResponse> updateStatus(@Valid @RequestBody StadiumStatusUpdateRequest request) {
        return ResponseEntity.ok(stadiumService.updateStadiumStatus(request));
    }

    private ApiMessageResponse message(String text, Long count) {
        return ApiMessageResponse.builder()
                .message(text)
                .affectedCount(count)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
