package pe.cineplus.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ShowtimeResponse(Long id, Long movieId, String movieTitle, Long roomId, String roomName,
                               LocalDateTime startDateTime, LocalDateTime endDateTime, BigDecimal price,
                               String format, String status, int availableSeats) {}