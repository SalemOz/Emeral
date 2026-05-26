package co.edu.usco.pw.emeraldenergy.controller;

import co.edu.usco.pw.emeraldenergy.dto.AuthResponse;
import co.edu.usco.pw.emeraldenergy.dto.LoginRequest;
import co.edu.usco.pw.emeraldenergy.dto.RegisterRequest;
import co.edu.usco.pw.emeraldenergy.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controlador REST para autenticación de usuarios.
 * Maneja login y registro. Los tokens JWT se devuelven en la respuesta.
 *
 * @see AuthService
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Login y registro de usuarios")
public class AuthController {

    private final AuthService authService;

    /**
     * Inicia sesión con email y contraseña.
     * @param request credenciales del usuario
     * @return token JWT + datos básicos del usuario
     */
    @Operation(summary = "Iniciar sesión", description = "Devuelve un token JWT válido por 24 horas")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    /**
     * Registra un nuevo cliente en el sistema.
     * @param request datos del nuevo usuario
     * @return token JWT generado automáticamente + datos del usuario
     */
    @Operation(summary = "Registrar nuevo cliente")
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(201).body(authService.register(request));
    }

    /**
     * Cierra la sesión del usuario. Como JWT es stateless, el logout es responsabilidad del cliente.
     * @return mensaje de confirmación
     */
    @Operation(summary = "Cerrar sesión")
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        return ResponseEntity.ok(Map.of("mensaje", "Sesión cerrada correctamente"));
    }
}
