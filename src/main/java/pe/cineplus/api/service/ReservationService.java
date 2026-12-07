package pe.cineplus.api.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.cineplus.api.dto.*;
import pe.cineplus.api.entity.*;
import pe.cineplus.api.exception.ApiException;
import pe.cineplus.api.mapper.ApiMapper;
import pe.cineplus.api.repository.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ReservationService {
    private static final int HOLD_MINUTES = 15;
    private static final int CANCEL_LIMIT_MINUTES = 60;

    private final ReservationRepository reservations;
    private final AppUserRepository users;
    private final ShowtimeRepository showtimes;
    private final SeatRepository seats;
    private final ReservationDetailRepository details;
    private final PasswordEncoder encoder;

    public ReservationService(ReservationRepository reservations, AppUserRepository users, ShowtimeRepository showtimes,
                              SeatRepository seats, ReservationDetailRepository details, PasswordEncoder encoder) {
        this.reservations = reservations; this.users = users; this.showtimes = showtimes;
        this.seats = seats; this.details = details; this.encoder = encoder;
    }

    // ------------------------------------------------------------ consultas
    @Transactional(readOnly = true)
    public List<ReservationResponse> listAll() {
        return reservations.findAllByOrderByReservationDateDesc().stream().map(ApiMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> mine(String email) {
        return reservations.findByUserIdOrderByReservationDateDesc(currentUser(email).getId()).stream().map(ApiMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ReservationResponse get(Long id, String email) { return ApiMapper.toResponse(findAccessible(id, email)); }

    /** Devuelve la reserva solo si es del usuario o si el usuario es personal autorizado. */
    @Transactional(readOnly = true)
    public Reservation findAccessible(Long id, String email) {
        Reservation r = reservations.findById(id).orElseThrow(() -> ApiException.notFound("Reserva no encontrada"));
        AppUser u = currentUser(email);
        if (!isStaff(u) && !r.getUser().getId().equals(u.getId())) throw ApiException.forbidden("La reserva no te pertenece");
        return r;
    }

    // ------------------------------------------------------------ crear
    @Transactional
    public ReservationResponse create(ReservationRequest req, String email) {
        AppUser actor = currentUser(email);
        AppUser customer = actor;
        if (req.customerDni() != null && !req.customerDni().isBlank()) {
            if (!("VENDEDOR".equals(actor.getRole()) || "ADMIN".equals(actor.getRole()))) {
                throw ApiException.forbidden("Solo vendedores y administradores reservan para otros clientes");
            }
            customer = users.findByDni(req.customerDni().trim()).orElseGet(() -> createWalkIn(req));
        }
        Showtime st = showtimes.findById(req.showtimeId()).orElseThrow(() -> ApiException.notFound("Función no encontrada"));
        if (!"PROGRAMADA".equals(st.getStatus())) throw ApiException.badRequest("La función no admite nuevas reservas");
        if (!st.getStartDateTime().isAfter(LocalDateTime.now())) throw ApiException.badRequest("La función ya comenzó");

        List<Long> ids = req.seatIds().stream().distinct().toList();
        List<Seat> chosen = seats.findByIdIn(ids);
        if (chosen.size() != ids.size()) throw ApiException.badRequest("Algún asiento no existe");
        for (Seat s : chosen) {
            if (!s.isActive() || !s.getRoom().getId().equals(st.getRoom().getId())) {
                throw ApiException.badRequest("El asiento " + s.getSeatCode() + " no pertenece a la sala de la función");
            }
        }
        Set<Long> taken = new HashSet<>(details.findTakenSeatIds(st.getId()));
        List<String> clash = chosen.stream().filter(s -> taken.contains(s.getId())).map(Seat::getSeatCode).sorted().toList();
        if (!clash.isEmpty()) throw ApiException.conflict("Asientos ya reservados: " + String.join(", ", clash));

        Reservation r = new Reservation();
        r.setReservationCode("RES-" + randomCode(8));
        r.setUser(customer); r.setShowtime(st);
        r.setReservationDate(LocalDateTime.now());
        r.setTotalAmount(st.getPrice().multiply(BigDecimal.valueOf(chosen.size())));
        r.setStatus(req.pending() ? "PENDIENTE" : "CONFIRMADA");
        r.setExpirationDate(req.pending() ? LocalDateTime.now().plusMinutes(HOLD_MINUTES) : null);
        for (Seat s : chosen) {
            ReservationDetail d = new ReservationDetail();
            d.setReservation(r); d.setShowtime(st); d.setSeat(s); d.setUnitPrice(st.getPrice()); d.setHoldFlag(1);
            r.getDetails().add(d);
        }
        if (!req.pending()) issueTicketsAndPayment(r, req.paymentMethod() == null ? "EFECTIVO" : req.paymentMethod());
        // saveAndFlush: si otro usuario tomó el asiento un instante antes, la restricción única falla aquí (-> 409)
        return ApiMapper.toResponse(reservations.saveAndFlush(r));
    }

    // ------------------------------------------------------------ confirmar / pagar
    @Transactional
    public ReservationResponse confirm(Long id) {
        return ApiMapper.toResponse(payPending(reservations.findById(id)
                .orElseThrow(() -> ApiException.notFound("Reserva no encontrada")), "EFECTIVO"));
    }

    @Transactional
    public PaymentResponse pay(PaymentRequest req, String email) {
        Reservation r = findAccessible(req.reservationId(), email);
        payPending(r, req.method());
        return ApiMapper.toResponse(r.getPayment());
    }

    private Reservation payPending(Reservation r, String method) {
        if (!"PENDIENTE".equals(r.getStatus())) throw ApiException.badRequest("Solo se pueden confirmar reservas pendientes");
        // revalidación en el servidor antes de confirmar
        if (r.getExpirationDate() != null && r.getExpirationDate().isBefore(LocalDateTime.now())) {
            release(r, "EXPIRADA");
            throw ApiException.badRequest("La reserva expiró");
        }
        Showtime st = r.getShowtime();
        if (!"PROGRAMADA".equals(st.getStatus()) || !st.getStartDateTime().isAfter(LocalDateTime.now())) {
            throw ApiException.badRequest("La función ya no admite confirmaciones");
        }
        r.setStatus("CONFIRMADA");
        r.setExpirationDate(null);
        issueTicketsAndPayment(r, method);
        return r;
    }

    // ------------------------------------------------------------ cancelar / expirar
    @Transactional
    public ReservationResponse cancel(Long id, String email) {
        Reservation r = findAccessible(id, email);
        AppUser u = currentUser(email);
        if ("CANCELADA".equals(r.getStatus()) || "EXPIRADA".equals(r.getStatus())) throw ApiException.badRequest("La reserva ya no está activa");
        boolean anyUsed = r.getDetails().stream().anyMatch(d -> d.getTicket() != null && d.getTicket().isUsed());
        if (anyUsed) throw ApiException.conflict("La reserva tiene entradas ya utilizadas");
        boolean admin = "ADMIN".equals(u.getRole());
        if (!admin && r.getShowtime().getStartDateTime().minusMinutes(CANCEL_LIMIT_MINUTES).isBefore(LocalDateTime.now())) {
            throw ApiException.badRequest("Solo se puede cancelar hasta 1 hora antes de la función");
        }
        release(r, "CANCELADA");
        return ApiMapper.toResponse(r);
    }

    @Transactional
    public void cancelAllForShowtime(Showtime st) {
        // se llama desde ShowtimeService (misma transacción)
        for (Reservation r : reservations.findAll()) {
            if (r.getShowtime().getId().equals(st.getId())
                    && ("PENDIENTE".equals(r.getStatus()) || "CONFIRMADA".equals(r.getStatus()))) {
                release(r, "CANCELADA");
            }
        }
    }

    /** Job programado: libera los asientos de reservas pendientes vencidas. */
    @Transactional
    public int expirePending() {
        List<Reservation> overdue = reservations.findByStatusAndExpirationDateBefore("PENDIENTE", LocalDateTime.now());
        overdue.forEach(r -> release(r, "EXPIRADA"));
        return overdue.size();
    }

    // ------------------------------------------------------------ utilidades
    private void release(Reservation r, String newStatus) {
        r.setStatus(newStatus);
        for (ReservationDetail d : r.getDetails()) {
            d.setHoldFlag(null);                                   // libera el asiento (permite reservarlo de nuevo)
            if (d.getTicket() != null) d.getTicket().setStatus("ANULADA");
        }
        if (r.getPayment() != null) r.getPayment().setStatus("REEMBOLSADO");
    }

    private void issueTicketsAndPayment(Reservation r, String method) {
        for (ReservationDetail d : r.getDetails()) {
            Ticket t = new Ticket();
            String code = "TKT-" + randomCode(8);
            t.setDetail(d); t.setTicketCode(code);
            t.setQrContent("CINEPLUS|" + code + "|" + d.getSeat().getSeatCode());
            t.setUsed(false); t.setStatus("VALIDA");
            d.setTicket(t);
        }
        Payment p = new Payment();
        p.setReservation(r); p.setAmount(r.getTotalAmount()); p.setMethod(method);
        p.setStatus("PAGADO"); p.setTransactionCode("SIM-" + randomCode(8));
        r.setPayment(p);
    }

    private AppUser createWalkIn(ReservationRequest req) {
        if (req.customerName() == null || req.customerName().isBlank()) throw ApiException.badRequest("Ingresa el nombre del cliente nuevo");
        String dni = req.customerDni().trim();
        if (!dni.matches("\\d{8}")) throw ApiException.badRequest("El DNI debe tener 8 dígitos");
        AppUser u = new AppUser();
        u.setName(req.customerName().trim()); u.setDni(dni); u.setEmail(dni + "@boleteria.cineplus.pe");
        u.setPasswordHash(encoder.encode(randomCode(12))); u.setRole("CLIENTE"); u.setActive(true);
        return users.save(u);
    }

    private AppUser currentUser(String email) {
        return users.findByEmailIgnoreCase(email).orElseThrow(() -> ApiException.forbidden("Usuario no válido"));
    }

    private boolean isStaff(AppUser u) { return List.of("VENDEDOR", "ADMIN", "GERENTE").contains(u.getRole()); }

    private String randomCode(int n) { return UUID.randomUUID().toString().replace("-", "").substring(0, n).toUpperCase(); }
}