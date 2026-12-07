package pe.cineplus.api.dto;

import jakarta.validation.constraints.NotBlank;

public record GenreRequest(@NotBlank String name, String description, boolean active) {}