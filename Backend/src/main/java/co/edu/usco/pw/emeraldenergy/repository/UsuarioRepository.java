package co.edu.usco.pw.emeraldenergy.repository;

import co.edu.usco.pw.emeraldenergy.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio JPA para la entidad Usuario.
 * Extiende JpaRepository para obtener CRUD básico automáticamente.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /** Busca un usuario activo por su email */
    Optional<Usuario> findByEmailAndActivoTrue(String email);

    /** Verifica si ya existe un email registrado */
    Boolean existsByEmail(String email);

    /** Devuelve todos los usuarios activos */
    java.util.List<Usuario> findByActivoTrue();
}
