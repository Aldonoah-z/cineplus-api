package pe.cineplus.api.dto;

import java.time.LocalDate;

public record MovieResponse(Long id, String title, String synopsis, int duration, String classification,
                            LocalDate releaseDate, String posterUrl, String status, Long genreId, String genreName) {}