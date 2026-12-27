package tn.chifaa.api.controller;

import java.util.List;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import tn.chifaa.api.service.ConsentService;
import tn.chifaa.api.service.DataExportService;
import tn.chifaa.api.service.DataRequestService;
import tn.chifaa.api.service.dto.ConsentDTO;
import tn.chifaa.api.service.dto.MyDataRequestDTO;
import tn.chifaa.api.service.dto.NewDataRequestDTO;

/**
 * M7 et B5, côté utilisatrice : ses consentements, l'export de ses données et ses demandes.
 * Son identifiant vient toujours du jeton.
 */
@RestController
@RequestMapping("/api/my-data")
public class MyDataController {

    private final DataRequestService dataRequestService;
    private final ConsentService consentService;
    private final DataExportService dataExportService;

    public MyDataController(DataRequestService dataRequestService, ConsentService consentService,
                            DataExportService dataExportService) {
        this.dataRequestService = dataRequestService;
        this.consentService = consentService;
        this.dataExportService = dataExportService;
    }

    @GetMapping("/consents")
    public List<ConsentDTO> findMyConsents(@AuthenticationPrincipal Jwt token) {
        return consentService.findMine(token.getSubject());
    }

    @PostMapping("/consents/{consentId}/withdraw")
    public ConsentDTO withdrawMyConsent(@AuthenticationPrincipal Jwt token, @PathVariable String consentId) {
        return consentService.withdrawMine(token.getSubject(), consentId);
    }

    /** format : « json » ou « csv ». */
    @GetMapping("/export")
    public ResponseEntity<byte[]> export(@AuthenticationPrincipal Jwt token, @RequestParam String format) {
        return switch (format) {
            case "json" -> file("json", MediaType.APPLICATION_JSON, dataExportService.exportJson(token.getSubject()));
            case "csv" -> file("csv", MediaType.parseMediaType("text/csv;charset=UTF-8"),
                    dataExportService.exportCsv(token.getSubject()));
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Format inconnu : json ou csv");
        };
    }

    private static ResponseEntity<byte[]> file(String extension, MediaType type, byte[] content) {
        return ResponseEntity.ok().contentType(type)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("chifaa-mes-donnees." + extension).build().toString())
                .body(content);
    }

    @GetMapping("/requests")
    public List<MyDataRequestDTO> findMine(@AuthenticationPrincipal Jwt token) {
        return dataRequestService.findMine(token.getSubject());
    }

    @PostMapping("/requests")
    @ResponseStatus(HttpStatus.CREATED)
    public MyDataRequestDTO create(@AuthenticationPrincipal Jwt token,
                                   @Valid @RequestBody NewDataRequestDTO request) {
        return dataRequestService.create(token.getSubject(), request.type());
    }
}
