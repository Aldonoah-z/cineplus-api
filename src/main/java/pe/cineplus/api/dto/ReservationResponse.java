package pe.cineplus.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ReservationResponse(Long id, String reservationCode, Long userId, String userName, String userDni,
                                  Long showtimeId, String movieTitle, String roomName, LocalDateTime startDateTime,
                                  List<String> seats, BigDecimal totalAmount, String status,
                                  LocalDateTime reservationDate, LocalDateTime expirationDate) {}