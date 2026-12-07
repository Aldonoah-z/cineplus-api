package pe.cineplus.api.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record MovieRequest(
        @NotBlank String title,
        @Size(max = 1000) String synopsis,
        @Min(1) int duration,
        @NotBlank String classification,
        LocalDate releaseDate,
        String posterUrl,
        @NotBlank @Pattern(regexp = "EN_ESTRENO|PROXIMAMENTE|INACTIVA") String status,
        @NotNull Long genreId) {}