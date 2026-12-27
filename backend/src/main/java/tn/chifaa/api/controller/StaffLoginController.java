package tn.chifaa.api.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.chifaa.api.service.StaffAccountService;
import tn.chifaa.api.service.dto.StaffLoginRequestDTO;
import tn.chifaa.api.service.dto.StaffLoginResponseDTO;

/** B1 : connexion du personnel par identifiant et mot de passe. */
@RestController
@RequestMapping("/api/staff/login")
public class StaffLoginController {

    private final StaffAccountService staffAccountService;

    public StaffLoginController(StaffAccountService staffAccountService) {
        this.staffAccountService = staffAccountService;
    }

    @PostMapping
    public StaffLoginResponseDTO login(@Valid @RequestBody StaffLoginRequestDTO request) {
        return staffAccountService.login(request.login(), request.password());
    }
}
