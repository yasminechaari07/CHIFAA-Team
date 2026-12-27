package tn.chifaa.api.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** B2 : fiche écrite par l'équipe contenu. Statut, version et relecture sont gérés par le serveur. */
public record SheetEditDTO(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 50) String topic,
        @NotNull @Pattern(regexp = "Darija|French|MSA") String language,
        @NotBlank @Size(max = 10000) String contentText,
        @NotBlank @Size(max = 500) String sourceReference,
        /** null = non précisé. */
        @Pattern(regexp = "High|Moderate|Low|Expert opinion") String evidenceLevel
) {
}
