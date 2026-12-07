package pe.cineplus.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.cineplus.api.entity.Reservation;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserIdOrderByReservationDateDesc(Long userId);
    List<Reservation> findAllByOrderByReservationDateDesc();
    List<Reservation> findByStatusAndExpirationDateBefore(String status, LocalDateTime now);
    Optional<Reservation> findByReservationCode(String code);
    List<Reservation> findByStatusAndReservationDateBetween(String status, LocalDateTime from, LocalDateTime to);
    long countByStatus(String status);
}