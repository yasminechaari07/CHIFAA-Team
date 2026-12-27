package tn.chifaa.api.service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Nouveau compte de l'équipe. La longueur du mot de passe est vérifiée dans le service :
 * une annotation refusée écrirait le mot de passe dans les messages du serveur.
 */
public record NewStaffDTO(
        @NotBlank @Email @Size(max = 100) String login,
        @NotBlank String password,
        @NotBlank String role
) {
}
