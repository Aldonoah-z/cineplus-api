package pe.cineplus.api.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.cineplus.api.dto.GenreRequest;
import pe.cineplus.api.dto.GenreResponse;
import pe.cineplus.api.entity.Genre;
import pe.cineplus.api.exception.ApiException;
import pe.cineplus.api.mapper.ApiMapper;
import pe.cineplus.api.repository.GenreRepository;

import java.util.List;

@Service
public class GenreService {
    private final GenreRepository genres;

    public GenreService(GenreRepository genres) { this.genres = genres; }

    @Transactional(readOnly = true)
    public List<GenreResponse> list() { return genres.findAll().stream().map(ApiMapper::toResponse).toList(); }

    @Transactional
    public GenreResponse create(GenreRequest r) {
        if (genres.existsByNameIgnoreCase(r.name().trim())) throw ApiException.conflict("El género ya existe");
        Genre g = new Genre();
        fill(g, r);
        return ApiMapper.toResponse(genres.save(g));
    }

    @Transactional
    public GenreResponse update(Long id, GenreRequest r) {
        Genre g = find(id);
        if (genres.existsByNameIgnoreCaseAndIdNot(r.name().trim(), id)) throw ApiException.conflict("El género ya existe");
        fill(g, r);
        return ApiMapper.toResponse(g);
    }

    @Transactional
    public void deactivate(Long id) { find(id).setActive(false); }

    private void fill(Genre g, GenreRequest r) { g.setName(r.name().trim()); g.setDescription(r.description()); g.setActive(r.active()); }
    private Genre find(Long id) { return genres.findById(id).orElseThrow(() -> ApiException.notFound("Género no encontrado")); }
}