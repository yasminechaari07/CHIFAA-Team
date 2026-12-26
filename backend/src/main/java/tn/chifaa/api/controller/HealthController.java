package tn.chifaa.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.chifaa.api.service.HealthCheckinService;
import tn.chifaa.api.service.HealthConsentService;
import tn.chifaa.api.service.HealthJourneyService;
import tn.chifaa.api.service.dto.FertilityDTO;
import tn.chifaa.api.service.dto.HealthCheckinDTO;
import tn.chifaa.api.service.dto.HealthJourneyDTO;

/** M3 : espace santé. L'identifiant vient toujours du jeton, jamais de l'app. */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final HealthConsentService healthConsentService;
    private final HealthJourneyService healthJourneyService;
    private final HealthCheckinService healthCheckinService;

    public HealthController(HealthConsentService healthConsentService,
                            HealthJourneyService healthJourneyService,
                            HealthCheckinService healthCheckinService) {
        this.healthConsentService = healthConsentService;
        this.healthJourneyService = healthJourneyService;
        this.healthCheckinService = healthCheckinService;
    }

    /** 204 si l'espace santé est autorisé, 403 sans consentement santé en cours. */
    @GetMapping("/access")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void checkAccess(@AuthenticationPrincipal Jwt token) {
        healthConsentService.requireGiven(token.getSubject());
    }

    @GetMapping("/journey")
    public HealthJourneyDTO findJourney(@AuthenticationPrincipal Jwt token) {
        return healthJourneyService.find(token.getSubject());
    }

    @PutMapping("/journey")
    public HealthJourneyDTO saveJourney(@AuthenticationPrincipal Jwt token,
                                        @Valid @RequestBody HealthJourneyDTO journey) {
        return healthJourneyService.save(token.getSubject(), journey);
    }

    @PostMapping("/checkins")
    @ResponseStatus(HttpStatus.CREATED)
    public HealthCheckinDTO createCheckin(@AuthenticationPrincipal Jwt token,
                                          @Valid @RequestBody HealthCheckinDTO checkin) {
        return healthCheckinService.create(token.getSubject(), checkin);
    }

    @GetMapping("/checkins")
    public List<HealthCheckinDTO> findCheckins(@AuthenticationPrincipal Jwt token) {
        return healthCheckinService.findHistory(token.getSubject());
    }

    @GetMapping("/fertility")
    public FertilityDTO findFertility(@AuthenticationPrincipal Jwt token) {
        return healthJourneyService.findFertility(token.getSubject());
    }

    @PutMapping("/fertility")
    public FertilityDTO saveFertility(@AuthenticationPrincipal Jwt token, @RequestBody FertilityDTO choice) {
        return healthJourneyService.saveFertility(token.getSubject(), choice);
    }
}
