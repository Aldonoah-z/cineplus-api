package pe.cineplus.api.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.cineplus.api.dto.MovieRequest;
import pe.cineplus.api.dto.MovieResponse;
import pe.cineplus.api.entity.Genre;
import pe.cineplus.api.entity.Movie;
import pe.cineplus.api.exception.ApiException;
import pe.cineplus.api.mapper.ApiMapper;
import pe.cineplus.api.repository.GenreRepository;
import pe.cineplus.api.repository.MovieRepository;

@Service
public class MovieService {
    private final MovieRepository movies;
    private final GenreRepository genres;

    public MovieService(MovieRepository movies, GenreRepository genres) { this.movies = movies; this.genres = genres; }

    @Transactional(readOnly = true)
    public Page<MovieResponse> search(String q, String status, Long genreId, Pageable pageable) {
        String text = q == null ? "" : q.trim();
        String st = (status == null || status.isBlank()) ? null : status;
        return movies.search(text, st, genreId, pageable).map(ApiMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public MovieResponse get(Long id) { return ApiMapper.toResponse(find(id)); }

    @Transactional
    public MovieResponse create(MovieRequest r) {
        Movie m = new Movie();
        fill(m, r);
        return ApiMapper.toResponse(movies.save(m));
    }

    @Transactional
    public MovieResponse update(Long id, MovieRequest r) {
        Movie m = find(id);
        fill(m, r);
        return ApiMapper.toResponse(m);
    }

    /** Desactivación lógica: la película puede tener funciones y reservas históricas. */
    @Transactional
    public void deactivate(Long id) { find(id).setStatus("INACTIVA"); }

    private void fill(Movie m, MovieRequest r) {
        Genre g = genres.findById(r.genreId()).orElseThrow(() -> ApiException.badRequest("El género no existe"));
        m.setTitle(r.title().trim()); m.setSynopsis(r.synopsis()); m.setDuration(r.duration());
        m.setClassification(r.classification()); m.setReleaseDate(r.releaseDate());
        m.setPosterUrl(r.posterUrl()); m.setStatus(r.status()); m.setGenre(g);
    }

    private Movie find(Long id) { return movies.findById(id).orElseThrow(() -> ApiException.notFound("Película no encontrada")); }
}