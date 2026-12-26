package tn.chifaa.api.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Données d'une utilisatrice échangées avec le front.
 * userPid et registrationDate sont remplis par le serveur (ignorés en entrée).
 */
public record UserDTO(
        String userPid,
        @NotBlank String ageBand,
        @NotBlank String governorate,
        @NotBlank String preferredLanguage,
        String accessChannel,
        @NotNull Boolean ageConfirmed18plus,
        String registrationDate,
        String lastActiveDate
) {
}
