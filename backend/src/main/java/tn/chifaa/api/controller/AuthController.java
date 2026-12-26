package tn.chifaa.api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.chifaa.api.service.AccountService;
import tn.chifaa.api.service.OtpService;
import tn.chifaa.api.service.dto.OtpRequestDTO;
import tn.chifaa.api.service.dto.OtpSentDTO;
import tn.chifaa.api.service.dto.OtpVerifiedDTO;
import tn.chifaa.api.service.dto.OtpVerifyRequestDTO;
import tn.chifaa.api.service.dto.RegisterRequestDTO;
import tn.chifaa.api.service.dto.RegisterResponseDTO;

/** Code SMS et création du compte : aucune logique ici, tout est dans les services. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final OtpService otpService;
    private final AccountService accountService;

    public AuthController(OtpService otpService, AccountService accountService) {
        this.otpService = otpService;
        this.accountService = accountService;
    }

    @PostMapping("/otp")
    public OtpSentDTO requestCode(@Valid @RequestBody OtpRequestDTO request) {
        return new OtpSentDTO(otpService.sendCode(request.phone()));
    }

    @PostMapping("/otp/verify")
    public OtpVerifiedDTO verifyCode(@Valid @RequestBody OtpVerifyRequestDTO request) {
        return new OtpVerifiedDTO(otpService.verifyCode(request.phone(), request.code()));
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponseDTO register(@Valid @RequestBody RegisterRequestDTO request) {
        return accountService.register(request);
    }
}
