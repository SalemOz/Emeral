package co.edu.usco.pw.emeraldenergy.repository;

import co.edu.usco.pw.emeraldenergy.model.Cotizacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio JPA para la entidad Cotizacion.
 */
@Repository
public interface CotizacionRepository extends JpaRepository<Cotizacion, Long> {

    List<Cotizacion> findByUsuario_IdOrderByCreatedAtDesc(Long usuarioId);
}
