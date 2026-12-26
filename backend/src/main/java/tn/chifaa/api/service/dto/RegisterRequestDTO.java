package tn.chifaa.api.service.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Tout ce que l'app envoie à la création du compte (M1 + M2). */
public record RegisterRequestDTO(
        /** Format international, ex. +21612345678. */
        @NotBlank @Pattern(regexp = "\\+[0-9]{8,15}") String phone,
        /** Jeton reçu après la vérification du code SMS (POST /api/auth/otp/verify). */
        @NotBlank String verificationToken,
        /** Facultatif : chiffré dans identities.display_name_enc. */
        @Size(max = 50) String nickname,

        @NotNull @AssertTrue Boolean ageConfirmed18plus,
        @NotBlank @Pattern(regexp = "18\u201329|30\u201339|40\u201349|50\u201359|60\\+") String ageBand,
        @NotBlank @Pattern(regexp = "TN-[0-9]{2}") String governorate,
        @NotBlank @Pattern(regexp = "Darija|French|MSA|Mixed") String preferredLanguage,

        /** Version des textes de consentement affichés, ex. v0.1. */
        @NotBlank @Pattern(regexp = "v[0-9]+\\.[0-9]+") String consentVersion,
        /** Obligatoire : pas de compte sans accord pour le service. */
        @NotNull @AssertTrue Boolean serviceUseConsent,
        @NotNull Boolean healthDataConsent,
        @NotNull Boolean surveyConsent
) {
}
