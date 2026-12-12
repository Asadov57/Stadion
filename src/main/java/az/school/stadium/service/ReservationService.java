package az.school.stadium.service;

import az.school.stadium.dto.request.CancelRequestDto;
import az.school.stadium.dto.request.ReservationRequest;
import az.school.stadium.dto.response.AdminSlotSummaryResponse;
import az.school.stadium.dto.response.ReservationResponse;

import java.util.List;

public interface ReservationService {

    ReservationResponse createReservation(ReservationRequest request);

    ReservationResponse requestCancellation(CancelRequestDto request);

    List<AdminSlotSummaryResponse> getAdminSchedule();

    List<ReservationResponse> getAllReservations();

    ReservationResponse approveReservation(Long id);

    ReservationResponse rejectReservation(Long id);

    ReservationResponse approveCancellation(Long id);

    ReservationResponse rejectCancellation(Long id);

    void deleteReservation(Long id);

    long resetAllReservations();
}
