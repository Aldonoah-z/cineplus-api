package pe.cineplus.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.cineplus.api.entity.Genre;

public interface GenreRepository extends JpaRepository<Genre, Long> {
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}