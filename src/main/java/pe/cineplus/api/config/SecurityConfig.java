
package pe.cineplus.api.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import pe.cineplus.api.exception.ErrorResponse;
import pe.cineplus.api.security.JwtAuthFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final ObjectMapper mapper;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter, ObjectMapper mapper) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.mapper = mapper;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            .csrf(AbstractHttpConfigurer::disable)

            .sessionManagement(s ->
                s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

            	    // Autenticacion y registro
            	    .requestMatchers("/api/auth/**").permitAll()

            	    // Documentacion Swagger
            	    .requestMatchers(
            	        "/swagger-ui.html",
            	        "/swagger-ui/**",
            	        "/v3/api-docs/**"
            	    ).permitAll()

            	    // Consultas publicas de peliculas
            	    .requestMatchers(HttpMethod.GET,
            	        "/api/movies",
            	        "/api/movies/search",
            	        "/api/movies/*",
            	        "/api/movies/*/showtimes"
            	    ).permitAll()

            	    // Consultas publicas de generos
            	    .requestMatchers(HttpMethod.GET,
            	        "/api/genres"
            	    ).permitAll()

            	    // Consultas publicas de funciones y asientos
            	    .requestMatchers(HttpMethod.GET,
            	        "/api/showtimes",
            	        "/api/showtimes/*",
            	        "/api/showtimes/*/seats"
            	    ).permitAll()

            	    // Consultas publicas de productos
            	    .requestMatchers(HttpMethod.GET,
            	        "/api/products"
            	    ).permitAll()

            	    // Consultas publicas de salas y sus asientos
            	    .requestMatchers(HttpMethod.GET,
            	        "/api/rooms",
            	        "/api/rooms/*",
            	        "/api/rooms/*/seats"
            	    ).permitAll()

            	    // Las demas operaciones requieren autenticacion
            	    .anyRequest().authenticated()
            	)

            .exceptionHandling(e -> e
                .authenticationEntryPoint((req, res, ex) ->
                    writeError(
                        res,
                        401,
                        "Unauthorized",
                        "Token ausente o inválido"
                    )
                )
                .accessDeniedHandler((req, res, ex) ->
                    writeError(
                        res,
                        403,
                        "Forbidden",
                        "No tienes permiso para esta operación"
                    )
                )
            )

            .addFilterBefore(
                jwtAuthFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    private void writeError(
            HttpServletResponse res,
            int status,
            String error,
            String message
    ) throws java.io.IOException {

        res.setStatus(status);
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");

        mapper.writeValue(
            res.getWriter(),
            ErrorResponse.of(status, error, message)
        );
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config
    ) throws Exception {
        return config.getAuthenticationManager();
    }
}
