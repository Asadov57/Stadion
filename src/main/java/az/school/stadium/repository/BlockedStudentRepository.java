package az.school.stadium.repository;

import az.school.stadium.model.BlockedStudent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BlockedStudentRepository extends JpaRepository<BlockedStudent, Long> {

    boolean existsByEmailIgnoreCase(String email);

    Optional<BlockedStudent> findByEmailIgnoreCase(String email);

    List<BlockedStudent> findAllByOrderByBlockedAtDesc();
}
