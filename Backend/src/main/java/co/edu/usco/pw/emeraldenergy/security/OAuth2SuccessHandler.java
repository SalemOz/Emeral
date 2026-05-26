package co.edu.usco.pw.emeraldenergy.security;

import co.edu.usco.pw.emeraldenergy.model.Usuario;
import co.edu.usco.pw.emeraldenergy.repository.UsuarioRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Manejador de éxito para la autenticación OAuth2 con Google.
 *
 * <p>Cuando el usuario se autentica exitosamente con Google, este handler:
 * <ol>
 *   <li>Obtiene el email del perfil de Google</li>
 *   <li>Carga los datos del usuario desde la BD (ID, nombre, rol)</li>
 *   <li>Genera un JWT con claims personalizados (id, nombre, rol) usando {@link JwtUtil}</li>
 *   <li>Redirige al frontend con el token como parámetro de query</li>
 * </ol>
 * </p>
 *
 * <p>URL de redirección: {@code https://localhost:4200/auth/callback?token=XXX}</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    @Value("${app.frontend.url}")
    private String frontendUrl;

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;
    private final UsuarioRepository usuarioRepository;

    /**
     * Procesa el éxito de la autenticación OAuth2.
     * Genera un JWT con los datos del usuario (id, nombre, rol) y redirige al frontend Angular.
     *
     * @param request        la petición HTTP
     * @param response       la respuesta HTTP
     * @param authentication objeto de autenticación con los datos de Google
     * @throws IOException      si ocurre un error de I/O en la redirección
     * @throws ServletException si ocurre un error en el servlet
     */
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {

        OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
        String email = oauth2User.getAttribute("email");

        log.info("OAuth2 autenticación exitosa para: {}", email);

        // Cargar UserDetails desde la BD para incluir roles en el JWT
        UserDetails userDetails = userDetailsService.loadUserByUsername(email);

        // Cargar la entidad Usuario para obtener id, nombre y rol
        Usuario usuario = usuarioRepository.findByEmailAndActivoTrue(email)
                .orElseThrow(() -> new RuntimeException(
                        "Usuario OAuth2 no encontrado en la BD: " + email));

        // Incluir datos del usuario como claims personalizados en el JWT
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("id", usuario.getId());
        extraClaims.put("nombre", usuario.getNombre());
        extraClaims.put("rol", "ROLE_" + usuario.getRole().getNombre());

        String jwt = jwtUtil.generateToken(userDetails, extraClaims);

        // Redirigir al frontend con el token como parámetro
        String redirectUrl = frontendUrl + "/auth/callback?token=" + jwt;
        log.info("Redirigiendo a: {}", redirectUrl);

        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }
}
