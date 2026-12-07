package pe.cineplus.api.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.cineplus.api.entity.AppUser;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmailIgnoreCase(String email);
    Optional<AppUser> findByDni(String dni);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByDni(String dni);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
    boolean existsByDniAndIdNot(String dni, Long id);

    @Query("select u from AppUser u where lower(u.name) like lower(concat('%', :q, '%')) "
         + "or u.dni like concat('%', :q, '%') or lower(u.email) like lower(concat('%', :q, '%'))")
    Page<AppUser> search(@Param("q") String q, Pageable pageable);
}