package pe.cineplus.api.dto;

import jakarta.validation.constraints.*;

public record PaymentRequest(@NotNull Long reservationId,
                             @NotBlank @Pattern(regexp = "EFECTIVO|TARJETA|YAPE") String method) {}