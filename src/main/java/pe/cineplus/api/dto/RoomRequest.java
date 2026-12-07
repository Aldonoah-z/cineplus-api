package pe.cineplus.api.dto;

import jakarta.validation.constraints.*;

public record RoomRequest(
        @NotBlank String name,
        @NotBlank @Pattern(regexp = "2D|3D|IMAX|VIP") String roomType,
        @Min(1) @Max(26) int totalRows,
        @Min(1) @Max(30) int seatsPerRow,
        boolean active) {}