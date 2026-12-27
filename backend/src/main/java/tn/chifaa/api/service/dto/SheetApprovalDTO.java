package tn.chifaa.api.service.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** B2 : approbation clinique. Le code du relecteur vient du jeton, jamais de l'app. */
public record SheetApprovalDTO(
        /** Version lue par le relecteur : refus si la fiche a changé depuis. */
        @NotBlank String contentVersion,
        @NotNull LocalDate reviewDate,
        @NotNull LocalDate expiryDate
) {
}
