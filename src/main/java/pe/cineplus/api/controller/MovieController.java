package pe.cineplus.api.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.cineplus.api.dto.MovieRequest;
import pe.cineplus.api.dto.MovieResponse;
import pe.cineplus.api.dto.ShowtimeResponse;
import pe.cineplus.api.service.MovieService;
import pe.cineplus.api.service.ShowtimeService;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MovieController {
    private final MovieService movies;
    private final ShowtimeService showtimes;

    public MovieController(MovieService movies, ShowtimeService showtimes) { this.movies = movies; this.showtimes = showtimes; }

    @GetMapping
    public PagedModel<MovieResponse> list(Pageable pageable) { return new PagedModel<>(movies.search("", null, null, pageable)); }

    @GetMapping("/search")
    public PagedModel<MovieResponse> search(@RequestParam(required = false) String q, @RequestParam(required = false) String status,
                                            @RequestParam(required = false) Long genreId, Pageable pageable) {
        return new PagedModel<>(movies.search(q, status, genreId, pageable));
    }

    @GetMapping("/{id}")
    public MovieResponse get(@PathVariable Long id) { return movies.get(id); }

    @GetMapping("/{id}/showtimes")
    public List<ShowtimeResponse> showtimes(@PathVariable Long id) { return showtimes.byMovie(id); }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MovieResponse> create(@Valid @RequestBody MovieRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movies.create(r));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public MovieResponse update(@PathVariable Long id, @Valid @RequestBody MovieRequest r) { return movies.update(id, r); }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        movies.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}