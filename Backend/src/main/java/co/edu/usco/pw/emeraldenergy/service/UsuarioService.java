package co.edu.usco.pw.emeraldenergy.service;

import co.edu.usco.pw.emeraldenergy.exception.ResourceNotFoundException;
import co.edu.usco.pw.emeraldenergy.model.Usuario;
import co.edu.usco.pw.emeraldenergy.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio que contiene la lógica de negocio para la gestión de usuarios.
 */
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    /**
     * Devuelve todos los usuarios activos.
     */
    public List<Usuario> listarTodos() {
        return usuarioRepository.findByActivoTrue();
    }

    /**
     * Obtiene un usuario por ID. Lanza excepción si no existe o está inactivo.
     */
    public Usuario obtenerPorId(Long id) {
        return usuarioRepository.findById(id)
                .filter(Usuario::getActivo)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + id));
    }

    /**
     * Actualiza los datos personales de un usuario existente.
     * @param id    identificador del usuario
     * @param datos objeto con los campos a actualizar
     * @return Usuario actualizado
     */
    public Usuario actualizar(Long id, Usuario datos) {
        Usuario usuario = obtenerPorId(id);
        usuario.setNombre(datos.getNombre());
        usuario.setApellido(datos.getApellido());
        usuario.setTelefono(datos.getTelefono());
        usuario.setDireccion(datos.getDireccion());
        return usuarioRepository.save(usuario);
    }

    /**
     * Desactiva un usuario (soft delete). No se elimina físicamente de la base de datos.
     * @param id identificador del usuario
     */
    public void desactivar(Long id) {
        Usuario usuario = obtenerPorId(id);
        usuario.setActivo(false);
        usuarioRepository.save(usuario);
    }
}
