package az.school.stadium.repository;

import az.school.stadium.model.Reservation;
import az.school.stadium.model.ReservationStatus;
import az.school.stadium.model.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findAllByOrderByRegisteredAtDesc();

    List<Reservation> findByStatusInOrderByTimeSlotAsc(Collection<ReservationStatus> statuses);

    Optional<Reservation> findFirstByTimeSlotAndStatusIn(TimeSlot timeSlot, Collection<ReservationStatus> statuses);

    boolean existsByTimeSlotAndStatusIn(TimeSlot timeSlot, Collection<ReservationStatus> statuses);

    Optional<Reservation> findFirstByEmailIgnoreCaseAndStatusIn(String email, Collection<ReservationStatus> statuses);

    List<Reservation> findByEmailIgnoreCaseAndStatusIn(String email, Collection<ReservationStatus> statuses);
}
