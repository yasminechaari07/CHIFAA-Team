package tn.chifaa.api.service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Modification d'un compte de l'équipe. Longueur du mot de passe : voir NewStaffDTO. */
public record StaffUpdateDTO(
        @NotBlank @Email @Size(max = 100) String login,
        /** null ou vide : le mot de passe ne change pas. */
        String password,
        @NotBlank String role
) {
}
