package tn.chifaa.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;

import tn.chifaa.api.security.StaffRole;
import tn.chifaa.api.security.TokenFactory;
import tn.chifaa.api.security.TokenRoles;

/**
 * Qui a le droit d'appeler quelle adresse. Une adresse absente de cette liste est refusée.
 * Sans jeton valide : 401. Avec un jeton d'un autre rôle : 403.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, TokenRoles tokenRoles) throws Exception {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(tokenRoles);
        http
                // API REST appelée par l'app Android, sans session ni formulaire : pas de CSRF.
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Connexion et inscription : ouvertes à tous.
                        // /error : sinon les erreurs (400, 404...) arrivent en 403 au client.
                        .requestMatchers("/api/auth/otp", "/api/auth/otp/verify", "/api/auth/register",
                                "/api/v1/auth/login", "/api/v1/auth/login/otp", "/api/staff/login",
                                "/error").permitAll()

                        // Back-office : un espace par rôle.
                        .requestMatchers("/api/staff/data/**").hasRole(StaffRole.DATA_STEWARD.name())
                        .requestMatchers("/api/staff/review/**").hasRole(StaffRole.CLINICAL_REVIEWER.name())
                        .requestMatchers("/api/staff/safety/**").hasRole(StaffRole.SAFETY_REVIEWER.name())
                        .requestMatchers("/api/staff/content/**").hasRole(StaffRole.CONTENT_TEAM.name())
                        .requestMatchers("/api/staff/admin/**").hasRole(StaffRole.ADMIN.name())

                        // Utilisatrice : seulement son propre compte.
                        .requestMatchers(HttpMethod.GET, "/api/users/{userPid}").access(ownAccount())
                        .requestMatchers(HttpMethod.PUT, "/api/users/{userPid}").access(ownAccount())
                        .requestMatchers("/api/v1/auth/me", "/api/health/**", "/api/chat/**",
                                "/api/library/**", "/api/directory/**", "/api/game/**",
                                "/api/my-data/**").hasRole(TokenFactory.USER)

                        .anyRequest().denyAll())
                // Jeton lu dans l'en-tête « Authorization: Bearer ... » ; absent ou invalide : 401.
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(converter)));
        return http.build();
    }

    /** L'identifiant de l'adresse doit être celui du jeton. */
    private static AuthorizationManager<RequestAuthorizationContext> ownAccount() {
        return (authentication, context) -> new AuthorizationDecision(
                authentication.get().getAuthorities().stream()
                        .anyMatch(role -> ("ROLE_" + TokenFactory.USER).equals(role.getAuthority()))
                        && authentication.get().getName().equals(context.getVariables().get("userPid")));
    }

    /** Mots de passe du personnel : seule l'empreinte BCrypt est enregistrée. */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
