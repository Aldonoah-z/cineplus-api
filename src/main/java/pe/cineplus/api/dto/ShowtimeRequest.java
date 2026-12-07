package pe.cineplus.api.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ShowtimeRequest(
        @NotNull Long movieId,
        @NotNull Long roomId,
        @NotNull LocalDateTime startDateTime,
        @NotNull @DecimalMin("0.01") BigDecimal price,
        @NotBlank @Pattern(regexp = "2D|3D|IMAX|XD") String format,
        @NotBlank @Pattern(regexp = "PROGRAMADA|CANCELADA") String status) {}