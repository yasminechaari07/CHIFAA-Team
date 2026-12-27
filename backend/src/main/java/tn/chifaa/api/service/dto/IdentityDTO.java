package tn.chifaa.api.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Numéro et surnom déchiffrés d'une utilisatrice, à consulter ou à rectifier. */
public record IdentityDTO(
        @NotBlank @Pattern(regexp = "\\+[0-9]{8,15}") String phone,
        /** Vide si aucun surnom n'a été donné. */
        @Size(max = 40) String nickname
) {
}
