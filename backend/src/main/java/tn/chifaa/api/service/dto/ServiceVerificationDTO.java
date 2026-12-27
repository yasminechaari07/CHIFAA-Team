package tn.chifaa.api.service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** B4 : le service a été vérifié aujourd'hui, par ce moyen. */
public record ServiceVerificationDTO(@NotNull @Pattern(regexp = METHODS) String verificationMethod) {

    static final String METHODS = "Phone call|Site visit|Partner confirmation";
}
