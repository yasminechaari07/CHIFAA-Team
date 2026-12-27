package tn.chifaa.api.service.dto;

import jakarta.validation.constraints.NotBlank;

/** Confirmation d'une suppression définitive de compte. */
public record AccountDeletionDTO(
        /** Numéro de la demande, recopié par le responsable des données. */
        @NotBlank String confirmation
) {
}
