package pe.cineplus.api.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.cineplus.api.dto.TicketResponse;
import pe.cineplus.api.dto.ValidateTicketRequest;
import pe.cineplus.api.entity.Ticket;
import pe.cineplus.api.exception.ApiException;
import pe.cineplus.api.mapper.ApiMapper;
import pe.cineplus.api.repository.TicketRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TicketService {
    private final TicketRepository tickets;
    private final ReservationService reservations;

    public TicketService(TicketRepository tickets, ReservationService reservations) {
        this.tickets = tickets; this.reservations = reservations;
    }

    @Transactional(readOnly = true)
    public TicketResponse get(Long id, String email) {
        Ticket t = tickets.findById(id).orElseThrow(() -> ApiException.notFound("Entrada no encontrada"));
        reservations.findAccessible(t.getDetail().getReservation().getId(), email);
        return ApiMapper.toResponse(t);
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> byReservation(Long reservationId, String email) {
        reservations.findAccessible(reservationId, email);
        return tickets.findByDetailReservationId(reservationId).stream().map(ApiMapper::toResponse).toList();
    }

    /** Consulta o registra el ingreso. Una entrada utilizada no puede validarse otra vez. */
    @Transactional
    public TicketResponse validate(ValidateTicketRequest req) {
        Ticket t = tickets.findByTicketCodeIgnoreCase(req.code().trim())
                .orElseThrow(() -> ApiException.notFound("Entrada no encontrada"));
        if (req.checkIn()) {
            if (t.isUsed()) throw ApiException.conflict("La entrada ya fue utilizada");
            if (!"VALIDA".equals(t.getStatus())) throw ApiException.conflict("La entrada está " + t.getStatus().toLowerCase());
            t.setUsed(true); t.setUsedAt(LocalDateTime.now()); t.setStatus("UTILIZADA");
        }
        return ApiMapper.toResponse(t);
    }
}