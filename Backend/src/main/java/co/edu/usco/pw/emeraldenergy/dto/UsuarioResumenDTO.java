package co.edu.usco.pw.emeraldenergy.dto;

import co.edu.usco.pw.emeraldenergy.model.Usuario;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO con los datos mínimos del usuario que se devuelven en respuestas de pedidos.
 * Excluye información sensible como passwordHash.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResumenDTO {

    private Long id;
    private String nombre;
    private String email;

    public static UsuarioResumenDTO from(Usuario usuario) {
        return new UsuarioResumenDTO(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail()
        );
    }
}
