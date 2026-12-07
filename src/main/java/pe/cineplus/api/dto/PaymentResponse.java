package pe.cineplus.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(Long id, Long reservationId, LocalDateTime paymentDate, BigDecimal amount,
                              String method, String status, String transactionCode) {}