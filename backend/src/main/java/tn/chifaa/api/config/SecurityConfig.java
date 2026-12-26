package tn.chifaa.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/** Ouvre /api/users à l'application mobile ; le reste demande une authentification. */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // API REST appelée par l'app Android, sans session ni formulaire : pas de CSRF.
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // /error : sinon les erreurs (400, 404...) arrivent en 403 au client.
                        .requestMatchers("/api/users/**", "/api/auth/otp", "/api/auth/otp/verify", "/api/auth/register", "/error").permitAll()
                        .anyRequest().authenticated());
        return http.build();
    }
}
