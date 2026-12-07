package pe.cineplus.api.dto;

import jakarta.validation.constraints.*;
import java.util.List;

/** customerDni: solo lo usa el vendedor/admin (venta presencial); si es null se reserva para el usuario autenticado.
 *  pending=true crea la reserva PENDIENTE con expiración; false la crea CONFIRMADA con pago simulado. */
public record ReservationRequest(
        @NotNull Long showtimeId,
        @NotEmpty List<Long> seatIds,
        String customerDni,
        String customerName,
        @Pattern(regexp = "EFECTIVO|TARJETA|YAPE") String paymentMethod,
        boolean pending) {}