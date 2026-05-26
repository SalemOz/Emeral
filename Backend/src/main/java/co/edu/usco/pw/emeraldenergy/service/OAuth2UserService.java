package co.edu.usco.pw.emeraldenergy.service;

import co.edu.usco.pw.emeraldenergy.model.Role;
import co.edu.usco.pw.emeraldenergy.model.Usuario;
import co.edu.usco.pw.emeraldenergy.repository.RoleRepository;
import co.edu.usco.pw.emeraldenergy.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Servicio que procesa el usuario autenticado via OAuth2 (Google).
 *
 * <p>Cuando un usuario inicia sesión con Google, este servicio:
 * <ol>
 *   <li>Recibe los atributos del perfil de Google (email, nombre, foto)</li>
 *   <li>Busca si el usuario ya existe en la BD por su email</li>
 *   <li>Si no existe, lo registra automáticamente con rol CLIENTE</li>
 *   <li>Devuelve el {@link OAuth2User} para que Spring Security continúe el flujo</li>
 * </ol>
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OAuth2UserService extends DefaultOAuth2UserService {

    private final UsuarioRepository usuarioRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Carga y procesa el usuario OAuth2 autenticado por Google.
     * Si el usuario no existe en la base de datos, es creado automáticamente.
     *
     * @param userRequest información de la solicitud OAuth2 (proveedor, token, etc.)
     * @return el {@link OAuth2User} con los atributos del perfil de Google
     * @throws OAuth2AuthenticationException si ocurre un error durante la autenticación
     */
    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);

        String email = oauth2User.getAttribute("email");
        String nombre = oauth2User.getAttribute("given_name");
        String apellido = oauth2User.getAttribute("family_name");

        // Si given_name no viene, usar el name completo
        if (nombre == null) {
            String fullName = oauth2User.getAttribute("name");
            if (fullName != null && fullName.contains(" ")) {
                nombre = fullName.split(" ")[0];
                apellido = fullName.substring(fullName.indexOf(" ") + 1);
            } else {
                nombre = fullName != null ? fullName : "Usuario";
                apellido = "Google";
            }
        }
        if (apellido == null) {
            apellido = "Google";
        }

        log.info("Usuario OAuth2 autenticado con Google: {}", email);

        // Buscar si ya existe en la BD (sin filtro de activo para no bloquear OAuth)
        if (!usuarioRepository.existsByEmail(email)) {
            log.info("Registrando nuevo usuario Google en la BD: {}", email);
            registrarNuevoUsuarioGoogle(email, nombre, apellido);
        }

        return oauth2User;
    }

    /**
     * Registra un nuevo usuario proveniente de Google con rol CLIENTE.
     * La contraseña se establece vacía ya que el login es via OAuth2.
     *
     * @param email    email del usuario obtenido de Google
     * @param nombre   nombre del usuario
     * @param apellido apellido del usuario
     */
    private void registrarNuevoUsuarioGoogle(String email, String nombre, String apellido) {
        Role roleCliente = roleRepository.findByNombre("CLIENTE")
                .orElseThrow(() -> new RuntimeException("Rol CLIENTE no encontrado en la base de datos"));

        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setEmail(email);
        nuevoUsuario.setNombre(nombre);
        nuevoUsuario.setApellido(apellido);
        // Placeholder no usable: el usuario se autentica via Google, pero la entidad exige password no vacío.
        nuevoUsuario.setPasswordHash(passwordEncoder.encode(UUID.randomUUID().toString()));
        nuevoUsuario.setActivo(true);
        nuevoUsuario.setRole(roleCliente);

        usuarioRepository.save(nuevoUsuario);
        log.info("Usuario Google registrado exitosamente: {} {}", nombre, apellido);
    }
}
