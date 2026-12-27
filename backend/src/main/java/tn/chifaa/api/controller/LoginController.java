package tn.chifaa.api.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.chifaa.api.service.AccountService;
import tn.chifaa.api.service.dto.AccountDTO;
import tn.chifaa.api.service.dto.LoginResponseDTO;
import tn.chifaa.api.service.dto.OtpRequestDTO;
import tn.chifaa.api.service.dto.OtpSentDTO;
import tn.chifaa.api.service.dto.OtpVerifyRequestDTO;

/** Connexion d'un compte existant et lecture de son propre compte. */
@RestController
@RequestMapping("/api/v1/auth")
public class LoginController {

    private final AccountService accountService;

    public LoginController(AccountService accountService) {
        this.accountService = accountService;
    }

    /** Étape 1 : code envoyé seulement si le numéro a un compte, sinon 404. */
    @PostMapping("/login/otp")
    public OtpSentDTO requestCode(@Valid @RequestBody OtpRequestDTO request) {
        return new OtpSentDTO(accountService.sendLoginCode(request.phone()));
    }

    /** Étape 2 : code vérifié, jeton de connexion renvoyé. */
    @PostMapping("/login")
    public LoginResponseDTO login(@Valid @RequestBody OtpVerifyRequestDTO request) {
        return new LoginResponseDTO(accountService.login(request.phone(), request.code()));
    }

    /** L'identifiant vient du jeton, jamais d'un paramètre envoyé par l'app. */
    @GetMapping("/me")
    public AccountDTO me(@AuthenticationPrincipal Jwt token) {
        return accountService.findAccount(token.getSubject());
    }
}
