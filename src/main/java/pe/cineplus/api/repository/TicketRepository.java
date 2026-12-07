package pe.cineplus.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.cineplus.api.entity.Ticket;
import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    Optional<Ticket> findByTicketCodeIgnoreCase(String code);
    List<Ticket> findByDetailReservationId(Long reservationId);
}