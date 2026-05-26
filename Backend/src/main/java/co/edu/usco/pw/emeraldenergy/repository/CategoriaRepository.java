package co.edu.usco.pw.emeraldenergy.repository;

import co.edu.usco.pw.emeraldenergy.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio JPA para la entidad Categoria.
 * Provee operaciones CRUD estándar heredadas de JpaRepository.
 */
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {}
