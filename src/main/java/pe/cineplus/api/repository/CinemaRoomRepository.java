package pe.cineplus.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.cineplus.api.entity.CinemaRoom;

public interface CinemaRoomRepository extends JpaRepository<CinemaRoom, Long> {
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}