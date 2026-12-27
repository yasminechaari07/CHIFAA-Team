package tn.chifaa.api.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.chifaa.api.service.SafetyService;
import tn.chifaa.api.service.dto.SafetyEventDTO;
import tn.chifaa.api.service.dto.SafetyEventUpdateDTO;

/** Espace Référent sécurité (B3). Rôle vérifié dans SecurityConfig. */
@RestController
@RequestMapping("/api/staff/safety")
public class SafetyController {

    private final SafetyService safetyService;

    public SafetyController(SafetyService safetyService) {
        this.safetyService = safetyService;
    }

    @GetMapping("/events")
    public List<SafetyEventDTO> findEvents(@AuthenticationPrincipal Jwt token) {
        return safetyService.findEvents(token.getSubject());
    }

    @GetMapping("/events/{eventId}")
    public SafetyEventDTO findEvent(@AuthenticationPrincipal Jwt token, @PathVariable String eventId) {
        return safetyService.findEvent(token.getSubject(), eventId);
    }

    @PutMapping("/events/{eventId}")
    public SafetyEventDTO update(@AuthenticationPrincipal Jwt token, @PathVariable String eventId,
                                 @Valid @RequestBody SafetyEventUpdateDTO update) {
        return safetyService.update(token.getSubject(), eventId, update);
    }

    @GetMapping("/reviewers")
    public List<String> findReviewers() {
        return safetyService.findReviewers();
    }
}
