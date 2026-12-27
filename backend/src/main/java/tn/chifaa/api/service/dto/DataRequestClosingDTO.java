package tn.chifaa.api.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Clôture d'une demande. */
public record DataRequestClosingDTO(
        /** Réponse, que l'utilisatrice pourra lire. */
        @NotBlank @Size(max = 500) String outcome,
        /** Autorité de protection des données (INPDP) prévenue ; seulement pour un incident. */
        @NotNull Boolean inpdpNotified
) {
}
