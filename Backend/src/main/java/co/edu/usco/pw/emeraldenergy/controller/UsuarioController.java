package co.edu.usco.pw.emeraldenergy.controller;

import co.edu.usco.pw.emeraldenergy.model.Usuario;
import co.edu.usco.pw.emeraldenergy.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para la gestión de usuarios.
 *
 * <p>Solo ADMIN puede listar todos los usuarios y eliminarlos.
 * ADMIN y el propio CLIENTE pueden consultar y actualizar su perfil.</p>
 */
@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Gestión de usuarios del sistema")
@SecurityRequirement(name = "Bearer")
public class UsuarioController {

    private final UsuarioService usuarioService;

    /**
     * Lista todos los usuarios activos. Solo ADMIN.
     */
    @Operation(summary = "Listar todos los usuarios")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Usuario>> listar() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    /**
     * Obtiene un usuario por su ID. ADMIN o el propio CLIENTE.
     * @param id identificador del usuario
     */
    @Operation(summary = "Obtener usuario por ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('CLIENTE') and @usuarioService.obtenerPorId(#id).email == authentication.name)")
    public ResponseEntity<Usuario> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.obtenerPorId(id));
    }

    /**
     * Actualiza los datos personales de un usuario. ADMIN o el propio CLIENTE.
     * @param id    identificador del usuario
     * @param datos objeto con los campos a actualizar
     */
    @Operation(summary = "Actualizar datos de usuario")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('CLIENTE') and @usuarioService.obtenerPorId(#id).email == authentication.name)")
    public ResponseEntity<Usuario> actualizar(@PathVariable Long id,
                                              @RequestBody Usuario datos) {
        return ResponseEntity.ok(usuarioService.actualizar(id, datos));
    }

    /**
     * Desactiva un usuario (soft delete). Solo ADMIN.
     * @param id identificador del usuario
     */
    @Operation(summary = "Desactivar usuario (soft delete)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        usuarioService.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
