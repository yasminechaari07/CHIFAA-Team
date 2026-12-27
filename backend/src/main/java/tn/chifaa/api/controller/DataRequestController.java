package tn.chifaa.api.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.chifaa.api.service.DataRequestService;
import tn.chifaa.api.service.dto.AccountDeletionDTO;
import tn.chifaa.api.service.dto.DataRequestClosingDTO;
import tn.chifaa.api.service.dto.DataRequestDTO;

/** B5, côté responsable des données : traiter les demandes. Rôle vérifié dans SecurityConfig. */
@RestController
@RequestMapping("/api/staff/data/requests")
public class DataRequestController {

    private final DataRequestService dataRequestService;

    public DataRequestController(DataRequestService dataRequestService) {
        this.dataRequestService = dataRequestService;
    }

    @GetMapping
    public List<DataRequestDTO> findAll(@AuthenticationPrincipal Jwt token) {
        return dataRequestService.findAll(token.getSubject());
    }

    @GetMapping("/{requestId}")
    public DataRequestDTO find(@AuthenticationPrincipal Jwt token, @PathVariable String requestId) {
        return dataRequestService.find(token.getSubject(), requestId);
    }

    @PostMapping("/{requestId}/take")
    public DataRequestDTO take(@AuthenticationPrincipal Jwt token, @PathVariable String requestId) {
        return dataRequestService.take(token.getSubject(), requestId);
    }

    @PostMapping("/{requestId}/close")
    public DataRequestDTO close(@AuthenticationPrincipal Jwt token, @PathVariable String requestId,
                                @Valid @RequestBody DataRequestClosingDTO closing) {
        return dataRequestService.close(token.getSubject(), requestId, closing);
    }

    /** Irréversible : le numéro de la demande doit être recopié pour confirmer. */
    @PostMapping("/{requestId}/delete-account")
    public DataRequestDTO deleteAccount(@AuthenticationPrincipal Jwt token, @PathVariable String requestId,
                                        @Valid @RequestBody AccountDeletionDTO deletion) {
        return dataRequestService.deleteAccount(token.getSubject(), requestId, deletion.confirmation());
    }
}
