package tn.chifaa.api.service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** B3 : suivi d'un événement. */
public record SafetyEventUpdateDTO(
        /** null = attribué à personne. */
        String reviewerId,
        @NotNull @Pattern(regexp = "Open|In progress|Resolved|Closed") String status,
        @Pattern(regexp = "Resource shared|Human contacted|Referral|None needed") String actionTaken
) {
}
