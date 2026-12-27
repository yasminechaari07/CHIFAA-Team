package tn.chifaa.api.service.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** B4 : ajout ou modification d'un service. */
public record ServiceEditDTO(
        @NotBlank @Size(max = 200) String name,
        @NotNull @Pattern(regexp = "oncologie|psychologique|juridique|fertilité|financier|pairs"
                + "|prothèses et perruques|transport|aide CNAM") String serviceType,
        @NotNull @Pattern(regexp = "TN-[0-9]{2}") String governorate,
        @Size(max = 300) String address,
        @Pattern(regexp = "\\+?[0-9 ]{3,20}") String phone,
        @NotNull Set<@Pattern(regexp = "Darija|French|MSA") String> languages,
        @Pattern(regexp = "Free|Covered by CNAM|Paid|Unknown") String cost,
        /** Obligatoire à l'ajout ; ignorée ensuite (voir la route « verify »). */
        @Pattern(regexp = ServiceVerificationDTO.METHODS) String verificationMethod
) {
}
