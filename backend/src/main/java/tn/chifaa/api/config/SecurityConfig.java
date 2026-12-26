package tn.chifaa.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/** Ouvre /api/users à l'application mobile ; le reste demande un jeton de connexion. */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // API REST appelée par l'app Android, sans session ni formulaire : pas de CSRF.
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // /error : sinon les erreurs (400, 404...) arrivent en 403 au client.
                        .requestMatchers("/api/users/**", "/api/auth/otp", "/api/auth/otp/verify", "/api/auth/register",
                                "/api/v1/auth/login", "/error").permitAll()
                        .anyRequest().authenticated())
                // Jeton lu dans l'en-tête « Authorization: Bearer ... » ; absent ou invalide : 401.
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        return http.build();
    }
}
