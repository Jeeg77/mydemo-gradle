package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(
            HttpSecurity http,
            SupabaseJwtAuthenticationConverter supabaseJwtAuthenticationConverter) throws Exception {

        return http
                // Autenticazione tramite Bearer Token JWT:
                // non utilizziamo sessioni HTTP né form di login.
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Definizione degli endpoint accessibili senza JWT.
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/auth/register",
                                "/api/auth/login",
                                "/api/auth/refresh",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html")
                        .permitAll()

                        .requestMatchers("/actuator/health").permitAll()

                        // Tutti gli altri endpoint richiedono autenticazione.
                        .anyRequest().authenticated())

                // Delega a Spring Security la verifica dei JWT
                // attraverso il JwtDecoder configurato in SupabaseJwtConfig.
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(
                                        supabaseJwtAuthenticationConverter.create())))

                .build();
    }
}
