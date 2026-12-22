package com.tfg.ruben.AppGestion.Security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthFilter) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Públicos: login y registro
                        .requestMatchers(HttpMethod.POST, "/api/v1/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/student").permitAll()

                        // Solo Admin: listado completo, búsqueda y creación/borrado de planes
                        .requestMatchers(HttpMethod.GET, "/api/v1/student").hasRole("Admin")
                        .requestMatchers(HttpMethod.GET, "/api/v1/student/search").hasRole("Admin")
                        .requestMatchers(HttpMethod.POST, "/api/v1/social-plan").hasRole("Admin")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/social-plan/**").hasRole("Admin")

                        // Actividades: gestión solo Admin
                        .requestMatchers(HttpMethod.POST, "/api/v1/activity").hasRole("Admin")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/activity/**").hasRole("Admin")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/activity/**").hasRole("Admin")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/social-plan/*/add-activity/*").hasRole("Admin")

                        // Resto: autenticados (perfil propio, ver planes, unirse/salir)
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}