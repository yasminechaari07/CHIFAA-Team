package tn.chifaa.api.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.chifaa.api.service.DataStewardService;
import tn.chifaa.api.service.StatisticsService;
import tn.chifaa.api.service.dto.AccessLogPageDTO;
import tn.chifaa.api.service.dto.ConsentDTO;
import tn.chifaa.api.service.dto.IdentityDTO;
import tn.chifaa.api.service.dto.IdentitySummaryDTO;
import tn.chifaa.api.service.dto.StatisticsDTO;

/** Espace Responsable des données. Rôle vérifié dans SecurityConfig. */
@RestController
@RequestMapping("/api/staff/data")
public class DataStewardController {

    private final DataStewardService dataStewardService;
    private final StatisticsService statisticsService;

    public DataStewardController(DataStewardService dataStewardService, StatisticsService statisticsService) {
        this.dataStewardService = dataStewardService;
        this.statisticsService = statisticsService;
    }

    @GetMapping("/consents")
    public List<ConsentDTO> findConsents(@AuthenticationPrincipal Jwt token) {
        return dataStewardService.findConsents(token.getSubject());
    }

    @PostMapping("/consents/{consentId}/withdraw")
    public ConsentDTO withdrawConsent(@AuthenticationPrincipal Jwt token, @PathVariable String consentId) {
        return dataStewardService.withdrawConsent(token.getSubject(), consentId);
    }

    /** B6 : tous les filtres sont facultatifs. */
    @GetMapping("/access-log")
    public AccessLogPageDTO findAccessLog(@RequestParam(required = false) String staffId,
                                          @RequestParam(required = false) String action,
                                          @RequestParam(required = false) String recordRef,
                                          @RequestParam(required = false) String from,
                                          @RequestParam(defaultValue = "0") int page) {
        return dataStewardService.findAccessLog(staffId, action, recordRef, from, page);
    }

    /** B7 : aucun chiffre pour un groupe de moins de 5 personnes. */
    @GetMapping("/statistics")
    public StatisticsDTO findStatistics(@AuthenticationPrincipal Jwt token) {
        return statisticsService.findStatistics(token.getSubject());
    }

    @GetMapping("/identities")
    public List<IdentitySummaryDTO> findIdentities(@AuthenticationPrincipal Jwt token) {
        return dataStewardService.findIdentities(token.getSubject());
    }

    @GetMapping("/identities/{identityId}")
    public IdentityDTO findIdentity(@AuthenticationPrincipal Jwt token, @PathVariable String identityId) {
        return dataStewardService.findIdentity(token.getSubject(), identityId);
    }

    @PutMapping("/identities/{identityId}")
    public IdentityDTO updateIdentity(@AuthenticationPrincipal Jwt token, @PathVariable String identityId,
                                      @Valid @RequestBody IdentityDTO identity) {
        return dataStewardService.updateIdentity(token.getSubject(), identityId, identity);
    }
}
