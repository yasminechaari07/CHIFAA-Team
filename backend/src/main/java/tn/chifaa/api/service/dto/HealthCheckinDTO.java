package tn.chifaa.api.service.dto;

import java.time.LocalDate;
import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Bilan daté. checkinId est rempli par le serveur (ignoré en entrée). */
public record HealthCheckinDTO(
        String checkinId,
        /** Pas de date future : vérifié dans le service. */
        @NotNull LocalDate checkinDate,
        /**
         * Vide = aucun effet ressenti. Codes provisoires (SideEffect.java dans l'app) :
         * liste non vérifiée en attendant les 11 valeurs AT-073.
         */
        @NotNull @Size(max = 11) Set<@NotBlank @Size(max = 50) String> sideEffects
) {
}
