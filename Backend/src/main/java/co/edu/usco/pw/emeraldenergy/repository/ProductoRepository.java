package co.edu.usco.pw.emeraldenergy.repository;

import co.edu.usco.pw.emeraldenergy.model.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio JPA para la entidad Producto.
 */
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    /** Lista todos los productos activos con paginación */
    Page<Producto> findByActivoTrue(Pageable pageable);

    /** Busca productos activos por nombre o descripción (insensible a mayúsculas) */
    @Query("SELECT p FROM Producto p WHERE p.activo = true AND " +
           "(LOWER(p.nombre) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(p.descripcion) LIKE LOWER(CONCAT('%', :q, '%')))")
    List<Producto> buscarPorTexto(@Param("q") String query);

    /** Lista productos activos por categoría */
    List<Producto> findByCategoria_IdAndActivoTrue(Long categoriaId);
}
