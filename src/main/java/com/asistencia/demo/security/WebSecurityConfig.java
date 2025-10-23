package com.asistencia.demo.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;
@Configuration
@EnableMethodSecurity(prePostEnabled = true)
public class WebSecurityConfig {



    @Autowired
    private AuthTokenFilter authTokenFilter;

    

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configure(http)) // Habilitar CORS
            .csrf(csrf -> csrf.disable()) // Deshabilitar CSRF para APIs
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS) // Sin estado para JWT
            )
            .authorizeHttpRequests(auth -> auth
                // Swagger/OpenAPI docs
                .requestMatchers(
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/v2/api-docs",
                    "/webjars/**",
                    "/swagger-resources/**"
                ).permitAll()

                // Permitir acceso público solo a métodos GET
                .requestMatchers(HttpMethod.GET, "/api/empleados/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/supervisor/horarios/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/administradores/**").permitAll()

                // Restringir POST, PUT, DELETE a ADMIN
                .requestMatchers(HttpMethod.POST, "/api/empleados/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/empleados/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/empleados/**").hasRole("ADMIN")

                .requestMatchers(HttpMethod.POST, "/api/supervisor/horarios/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/supervisor/horarios/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/supervisor/horarios/**").hasRole("ADMIN")

                .requestMatchers(HttpMethod.POST, "/api/administradores/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/administradores/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/administradores/**").hasRole("ADMIN")

                // Ruta de autenticación pública
                .requestMatchers("/api/auth/**").permitAll()
                .anyRequest().authenticated() // El resto requiere autenticación
            );

        // Agregar nuestro filtro JWT antes del filtro de autenticación
        http.addFilterBefore(authTokenFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}