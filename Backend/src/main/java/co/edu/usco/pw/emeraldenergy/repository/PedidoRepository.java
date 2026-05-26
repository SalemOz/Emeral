package co.edu.usco.pw.emeraldenergy.repository;

import co.edu.usco.pw.emeraldenergy.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio JPA para la entidad Pedido.
 */
@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    /** Obtiene todos los pedidos de un usuario específico */
    List<Pedido> findByUsuario_IdOrderByCreatedAtDesc(Long usuarioId);

    /** Obtiene pedidos filtrados por estado */
    List<Pedido> findByEstadoOrderByCreatedAtDesc(String estado);
}
