package tn.chifaa.api.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Demande d'un code : le numéro sert de clé, le SMS part vers l'émulateur. */
public record OtpRequestDTO(@NotBlank @Pattern(regexp = "\\+[0-9]{8,15}") String phone) {
}
