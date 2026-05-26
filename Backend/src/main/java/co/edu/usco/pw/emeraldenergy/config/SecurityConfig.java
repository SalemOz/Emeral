package co.edu.usco.pw.emeraldenergy.config;

import co.edu.usco.pw.emeraldenergy.security.JwtFilter;
import co.edu.usco.pw.emeraldenergy.security.OAuth2SuccessHandler;
import co.edu.usco.pw.emeraldenergy.service.OAuth2UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuración de seguridad de Spring Security.
 *
 * <ul>
 *   <li>Rutas públicas: /api/auth/**, /api/productos (GET), /api/cotizaciones (POST)</li>
 *   <li>Rutas de ADMIN: /api/usuarios/**, /api/reportes/**</li>
 *   <li>Resto de rutas: requieren autenticación JWT</li>
 *   <li>OAuth2: GET /oauth2/authorization/google → login con Google, redirige al frontend con JWT</li>
 * </ul>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtFilter jwtFilter;
    private final UserDetailsService userDetailsService;
    private final OAuth2UserService oAuth2UserService;
    private final OAuth2SuccessHandler oAuth2SuccessHandler;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .authorizeHttpRequests(auth -> auth
                // Rutas públicas
                .requestMatchers(
                    "/api/auth/**",
                    "/api/productos",
                    "/api/productos/{id}",
                    "/api/productos/buscar",
                    "/api/cotizaciones",
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/api-docs/**",
                    // Endpoints OAuth2 son públicos (inicio del flujo y callback)
                    "/oauth2/**",
                    "/login/oauth2/**"
                ).permitAll()
                // Solo ADMIN
                .requestMatchers("/api/usuarios/**").hasRole("ADMIN")
                .requestMatchers("/api/reportes/**").hasRole("ADMIN")
                // ADMIN o VENDEDOR pueden gestionar productos
                .requestMatchers("/api/productos/**").hasAnyRole("ADMIN", "VENDEDOR")
                // Todo lo demás requiere autenticación
                .anyRequest().authenticated()
            )
            // OAuth2 necesita sesión temporal para el flujo de autorización
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            )
            // Configuración de login con Google OAuth2
            .oauth2Login(oauth2 -> oauth2
                .userInfoEndpoint(info -> info.userService(oAuth2UserService))
                .successHandler(oAuth2SuccessHandler)
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }
}
