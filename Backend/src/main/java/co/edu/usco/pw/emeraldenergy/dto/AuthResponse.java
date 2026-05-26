package co.edu.usco.pw.emeraldenergy.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * DTO de respuesta cuando el login es exitoso.
 * Contiene el token JWT y datos básicos del usuario.
 */
@Data
@AllArgsConstructor
public class AuthResponse {
    private Long id;
    private String token;
    private String email;
    private String nombre;
    private String rol;
}
