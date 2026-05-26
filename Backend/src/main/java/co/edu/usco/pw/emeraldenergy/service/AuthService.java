package co.edu.usco.pw.emeraldenergy.service;

import co.edu.usco.pw.emeraldenergy.dto.AuthResponse;
import co.edu.usco.pw.emeraldenergy.exception.ResourceNotFoundException;
import co.edu.usco.pw.emeraldenergy.dto.LoginRequest;
import co.edu.usco.pw.emeraldenergy.dto.RegisterRequest;
import co.edu.usco.pw.emeraldenergy.model.Role;
import co.edu.usco.pw.emeraldenergy.model.Usuario;
import co.edu.usco.pw.emeraldenergy.repository.RoleRepository;
import co.edu.usco.pw.emeraldenergy.repository.UsuarioRepository;
import co.edu.usco.pw.emeraldenergy.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Servicio que maneja la autenticación y registro de usuarios.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    /**
     * Autentica un usuario con email y contraseña.
     * @param request datos de login
     * @return AuthResponse con el token JWT
     */
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        Usuario usuario = usuarioRepository.findByEmailAndActivoTrue(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        return new AuthResponse(usuario.getId(), token, usuario.getEmail(), usuario.getNombre(),
                "ROLE_" + usuario.getRole().getNombre());
    }

    /**
     * Registra un nuevo cliente en el sistema.
     * @param request datos del nuevo usuario
     * @return AuthResponse con el token JWT generado automáticamente
     */
    public AuthResponse register(RegisterRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        Role roleCliente = roleRepository.findByNombre("CLIENTE")
                .orElseThrow(() -> new RuntimeException("Rol CLIENTE no encontrado"));

        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre());
        usuario.setApellido(request.getApellido());
        usuario.setEmail(request.getEmail());
        usuario.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        usuario.setTelefono(request.getTelefono());
        usuario.setDireccion(request.getDireccion());
        usuario.setRole(roleCliente);
        usuario.setActivo(true);

        usuarioRepository.save(usuario);

        UserDetails userDetails = userDetailsService.loadUserByUsername(usuario.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        return new AuthResponse(usuario.getId(), token, usuario.getEmail(), usuario.getNombre(), "ROLE_CLIENTE");
    }
}
