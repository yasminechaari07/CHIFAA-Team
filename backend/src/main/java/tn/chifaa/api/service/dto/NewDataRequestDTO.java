package tn.chifaa.api.service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** Nouvelle demande d'une utilisatrice sur ses données. */
public record NewDataRequestDTO(
        @NotNull @Pattern(regexp = "Access request|Rectification|Deletion request|Consent withdrawal|Incident / breach")
        String type
) {
}
