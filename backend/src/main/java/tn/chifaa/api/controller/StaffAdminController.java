package tn.chifaa.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.chifaa.api.service.StaffAdminService;
import tn.chifaa.api.service.dto.NewStaffDTO;
import tn.chifaa.api.service.dto.StaffMemberDTO;
import tn.chifaa.api.service.dto.StaffUpdateDTO;

/** Comptes de l'équipe. Rôle admin vérifié dans SecurityConfig. */
@RestController
@RequestMapping("/api/staff/admin/accounts")
public class StaffAdminController {

    private final StaffAdminService staffAdminService;

    public StaffAdminController(StaffAdminService staffAdminService) {
        this.staffAdminService = staffAdminService;
    }

    @GetMapping
    public List<StaffMemberDTO> findAll() {
        return staffAdminService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StaffMemberDTO create(@Valid @RequestBody NewStaffDTO account) {
        return staffAdminService.create(account);
    }

    @PutMapping("/{staffId}")
    public StaffMemberDTO update(@AuthenticationPrincipal Jwt token, @PathVariable String staffId,
                                 @Valid @RequestBody StaffUpdateDTO update) {
        return staffAdminService.update(token.getSubject(), staffId, update);
    }

    @PostMapping("/{staffId}/deactivate")
    public StaffMemberDTO deactivate(@AuthenticationPrincipal Jwt token, @PathVariable String staffId) {
        return staffAdminService.deactivate(token.getSubject(), staffId);
    }

    @PostMapping("/{staffId}/reactivate")
    public StaffMemberDTO reactivate(@PathVariable String staffId) {
        return staffAdminService.reactivate(staffId);
    }
}
