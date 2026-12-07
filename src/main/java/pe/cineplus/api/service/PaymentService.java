package pe.cineplus.api.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.cineplus.api.dto.PaymentRequest;
import pe.cineplus.api.dto.PaymentResponse;
import pe.cineplus.api.exception.ApiException;
import pe.cineplus.api.mapper.ApiMapper;
import pe.cineplus.api.repository.PaymentRepository;

@Service
public class PaymentService {
    private final ReservationService reservations;
    private final PaymentRepository payments;

    public PaymentService(ReservationService reservations, PaymentRepository payments) {
        this.reservations = reservations; this.payments = payments;
    }

    /** Pago simulado de una reserva pendiente: la confirma y emite sus entradas. */
    @Transactional
    public PaymentResponse pay(PaymentRequest req, String email) { return reservations.pay(req, email); }

    @Transactional(readOnly = true)
    public PaymentResponse byReservation(Long reservationId, String email) {
        reservations.findAccessible(reservationId, email);
        return payments.findByReservationId(reservationId).map(ApiMapper::toResponse)
                .orElseThrow(() -> ApiException.notFound("La reserva no tiene pago registrado"));
    }
}