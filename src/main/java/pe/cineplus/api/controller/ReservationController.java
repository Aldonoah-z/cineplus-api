package pe.cineplus.api.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pe.cineplus.api.dto.*;
import pe.cineplus.api.service.PaymentService;
import pe.cineplus.api.service.ReservationService;
import pe.cineplus.api.service.TicketService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ReservationController {
    private final ReservationService reservations;
    private final PaymentService payments;
    private final TicketService tickets;

    public ReservationController(ReservationService reservations, PaymentService payments, TicketService tickets) {
        this.reservations = reservations; this.payments = payments; this.tickets = tickets;
    }

    @GetMapping("/reservations")
    @PreAuthorize("hasAnyRole('ADMIN','VENDEDOR','GERENTE')")
    public List<ReservationResponse> listAll() { return reservations.listAll(); }

    @GetMapping("/reservations/me")
    public List<ReservationResponse> mine(Authentication auth) { return reservations.mine(auth.getName()); }

    @GetMapping("/reservations/{id}")
    public ReservationResponse get(@PathVariable Long id, Authentication auth) { return reservations.get(id, auth.getName()); }

    @PostMapping("/reservations")
    @PreAuthorize("hasAnyRole('CLIENTE','VENDEDOR','ADMIN')")
    public ResponseEntity<ReservationResponse> create(@Valid @RequestBody ReservationRequest r, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservations.create(r, auth.getName()));
    }

    @PatchMapping("/reservations/{id}/confirm")
    @PreAuthorize("hasAnyRole('VENDEDOR','ADMIN')")
    public ReservationResponse confirm(@PathVariable Long id) { return reservations.confirm(id); }

    @PatchMapping("/reservations/{id}/cancel")
    @PreAuthorize("hasAnyRole('CLIENTE','VENDEDOR','ADMIN')")
    public ReservationResponse cancel(@PathVariable Long id, Authentication auth) { return reservations.cancel(id, auth.getName()); }

    @PostMapping("/payments")
    @PreAuthorize("hasAnyRole('CLIENTE','VENDEDOR','ADMIN')")
    public ResponseEntity<PaymentResponse> pay(@Valid @RequestBody PaymentRequest r, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(payments.pay(r, auth.getName()));
    }

    @GetMapping("/reservations/{id}/payment")
    public PaymentResponse payment(@PathVariable Long id, Authentication auth) { return payments.byReservation(id, auth.getName()); }

    @GetMapping("/reservations/{id}/tickets")
    public List<TicketResponse> tickets(@PathVariable Long id, Authentication auth) { return tickets.byReservation(id, auth.getName()); }

    @GetMapping("/tickets/{id}")
    public TicketResponse ticket(@PathVariable Long id, Authentication auth) { return tickets.get(id, auth.getName()); }

    @PostMapping("/tickets/validate")
    @PreAuthorize("hasAnyRole('ENCARGADO','ADMIN')")
    public TicketResponse validate(@Valid @RequestBody ValidateTicketRequest r) { return tickets.validate(r); }
}