package tn.chifaa.api.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** Jetons des tests, avec le même droit que ceux d'une vraie connexion d'utilisatrice. */
final class TestTokens {

    private TestTokens() {
    }

    static RequestPostProcessor user(String userPid) {
        return jwt().jwt(token -> token.subject(userPid)).authorities(new SimpleGrantedAuthority("ROLE_USER"));
    }
}
