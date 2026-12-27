package tn.chifaa.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.chifaa.api.service.DataRequestService;
import tn.chifaa.api.service.dto.MyDataRequestDTO;
import tn.chifaa.api.service.dto.NewDataRequestDTO;

/** B5, côté utilisatrice : ses demandes. Son identifiant vient toujours du jeton. */
@RestController
@RequestMapping("/api/my-data/requests")
public class MyDataController {

    private final DataRequestService dataRequestService;

    public MyDataController(DataRequestService dataRequestService) {
        this.dataRequestService = dataRequestService;
    }

    @GetMapping
    public List<MyDataRequestDTO> findMine(@AuthenticationPrincipal Jwt token) {
        return dataRequestService.findMine(token.getSubject());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MyDataRequestDTO create(@AuthenticationPrincipal Jwt token,
                                   @Valid @RequestBody NewDataRequestDTO request) {
        return dataRequestService.create(token.getSubject(), request.type());
    }
}
