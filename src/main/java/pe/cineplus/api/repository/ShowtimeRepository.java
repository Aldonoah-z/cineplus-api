package pe.cineplus.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.cineplus.api.entity.Showtime;
import java.time.LocalDateTime;
import java.util.List;

public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {

    List<Showtime> findByMovieIdAndStatusAndStartDateTimeAfterOrderByStartDateTimeAsc(
            Long movieId, String status, LocalDateTime after);

    List<Showtime> findAllByOrderByStartDateTimeAsc();
    boolean existsByRoomId(Long roomId);

    @Query("select count(s) from Showtime s where s.room.id = :roomId and s.status <> 'CANCELADA' "
         + "and s.startDateTime < :end and s.endDateTime > :start")
    long countOverlap(@Param("roomId") Long roomId, @Param("start") LocalDateTime start,
                      @Param("end") LocalDateTime end);

    @Query("select count(s) from Showtime s where s.room.id = :roomId and s.status <> 'CANCELADA' "
         + "and s.startDateTime < :end and s.endDateTime > :start and s.id <> :excludeId")
    long countOverlapExcluding(@Param("roomId") Long roomId, @Param("start") LocalDateTime start,
                               @Param("end") LocalDateTime end, @Param("excludeId") Long excludeId);
}