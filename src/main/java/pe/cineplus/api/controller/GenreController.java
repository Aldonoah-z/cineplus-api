package pe.cineplus.api.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.cineplus.api.dto.GenreRequest;
import pe.cineplus.api.dto.GenreResponse;
import pe.cineplus.api.service.GenreService;

import java.util.List;

@RestController
@RequestMapping("/api/genres")
public class GenreController {
    private final GenreService genres;

    public GenreController(GenreService genres) { this.genres = genres; }

    @GetMapping
    public List<GenreResponse> list() { return genres.list(); }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GenreResponse> create(@Valid @RequestBody GenreRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(genres.create(r));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public GenreResponse update(@PathVariable Long id, @Valid @RequestBody GenreRequest r) { return genres.update(id, r); }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        genres.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}