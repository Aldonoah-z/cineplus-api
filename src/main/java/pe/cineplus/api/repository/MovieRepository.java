package pe.cineplus.api.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.cineplus.api.entity.Movie;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    @Query("select m from Movie m where lower(m.title) like lower(concat('%', :q, '%')) "
         + "and (:status is null or m.status = :status) and (:genreId is null or m.genre.id = :genreId)")
    Page<Movie> search(@Param("q") String q, @Param("status") String status,
                       @Param("genreId") Long genreId, Pageable pageable);
}