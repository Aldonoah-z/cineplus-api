package pe.cineplus.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.cineplus.api.entity.ReservationDetail;
import java.util.List;

public interface ReservationDetailRepository extends JpaRepository<ReservationDetail, Long> {
    /** Asientos tomados (holdFlag = 1) para una función. */
    @Query("select d.seat.id from ReservationDetail d where d.showtime.id = :showtimeId and d.holdFlag = 1")
    List<Long> findTakenSeatIds(@Param("showtimeId") Long showtimeId);

    @Query("select count(d) from ReservationDetail d where d.showtime.id = :showtimeId and d.holdFlag = 1")
    long countTaken(@Param("showtimeId") Long showtimeId);
}