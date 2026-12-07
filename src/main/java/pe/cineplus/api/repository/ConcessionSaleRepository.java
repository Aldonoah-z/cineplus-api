package pe.cineplus.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.cineplus.api.entity.ConcessionSale;

public interface ConcessionSaleRepository extends JpaRepository<ConcessionSale, Long> {
}