package com.eventsphere.config;

import com.eventsphere.security.SupabaseJwtAuthConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * OAuth2 Resource Server protecting API routes with Supabase-issued JWTs.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final SupabaseJwtAuthConverter supabaseJwtAuthConverter;

    public SecurityConfig(SupabaseJwtAuthConverter supabaseJwtAuthConverter) {
        this.supabaseJwtAuthConverter = supabaseJwtAuthConverter;
    }


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        // Public Interface module — no Supabase JWT required
                        .requestMatchers("/api/public/**").permitAll()
                        // WebSocket handshake; the STOMP CONNECT frame is authenticated in WebSocketConfig
                        .requestMatchers("/ws/**").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        // Policy 2.1 statement 2: role zones
                        .requestMatchers("/api/v1/superadmin/**").hasRole("SUPER_ADMIN")
                        .requestMatchers("/api/v1/tenantadmin/**").hasRole("TENANT_ADMIN")
                        .requestMatchers("/api/v1/organizers/tickets/validate")
                                .hasAnyRole("ORGANIZER", "CO_ORGANIZER", "GATE_SCANNER")
                        .requestMatchers("/api/v1/organizers/**").hasAnyRole("ORGANIZER", "CO_ORGANIZER")
                        .requestMatchers("/api/v1/gate/**").hasAnyRole("ORGANIZER", "CO_ORGANIZER", "GATE_SCANNER")
                        .requestMatchers("/api/v1/attendee/**").hasRole("ATTENDEE")
                        .requestMatchers("/api/v1/payouts/**").hasAnyRole("TENANT_ADMIN", "SUPER_ADMIN")
                        // Any signed-in user; object checks happen in the services
                        .requestMatchers("/api/identity/**", "/api/v1/notifications/**",
                                "/api/v1/events/**", "/api/v1/public/**").authenticated()
                        // Policy 2.1 statement 1: deny by default
                        .anyRequest().denyAll())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(supabaseJwtAuthConverter)));
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:3000", "https://eventsphere-ashy.vercel.app", "http://localhost:5173"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}