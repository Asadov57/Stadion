package az.school.stadium.controller;

import az.school.stadium.dto.request.CancelRequestDto;
import az.school.stadium.dto.request.ReservationRequest;
import az.school.stadium.dto.response.ReservationResponse;
import az.school.stadium.dto.response.StadiumSummaryResponse;
import az.school.stadium.service.ReservationService;
import az.school.stadium.service.StadiumService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PublicStadiumController {

    private final StadiumService stadiumService;
    private final ReservationService reservationService;

    @GetMapping("/health")
    public ResponseEntity<java.util.Map<String, String>> health() {
        return ResponseEntity.ok(java.util.Map.of("status", "UP"));
    }

    @GetMapping("/stadium/summary")
    public ResponseEntity<StadiumSummaryResponse> getStadiumSummary() {
        return ResponseEntity.ok(stadiumService.getStadiumSummary());
    }

    @PostMapping("/reservations")
    public ResponseEntity<ReservationResponse> createReservation(@Valid @RequestBody ReservationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationService.createReservation(request));
    }

    @PostMapping("/reservations/cancel-request")
    public ResponseEntity<ReservationResponse> requestCancellation(@Valid @RequestBody CancelRequestDto request) {
        return ResponseEntity.ok(reservationService.requestCancellation(request));
    }
}
