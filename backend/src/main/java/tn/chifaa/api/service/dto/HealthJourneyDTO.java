package tn.chifaa.api.service.dto;

import java.util.Set;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** « Mon parcours ». Aucune réponse n'est obligatoire : null = sans réponse. */
public record HealthJourneyDTO(
        @Pattern(regexp = "Breast|Cervical|Other|Prefer not to say") String cancerType,
        /** Codes provisoires (CarePhase.java dans l'app) : liste non vérifiée en attendant AT-007. */
        @Size(min = 1, max = 50) String carePhase,
        @Pattern(regexp = "<1 yr|1\u20132 yrs|3\u20135 yrs|>5 yrs") String diagnosisPeriodBand,
        /** L'année en cours est la borne haute, vérifiée dans le service. */
        @Min(1950) Integer diagnosisYear,
        Set<@NotNull @Pattern(regexp = "Surgery|Reconstruction|Chemotherapy|Radiotherapy|Hormone therapy"
                + "|Targeted therapy|Immunotherapy|Prefer not to say") String> treatments,
        @Pattern(regexp = "Public hospital|Private clinic|Abroad|Prefer not to say") String facilityType
) {
}
