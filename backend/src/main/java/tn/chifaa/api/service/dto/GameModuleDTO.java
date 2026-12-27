package tn.chifaa.api.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Module du jeu. moduleId est attribué par le serveur (ignoré en entrée). */
public record GameModuleDTO(
        String moduleId,
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 50) String topic,
        /** Faux : le module est caché aux utilisatrices. */
        @NotNull Boolean active
) {
}
