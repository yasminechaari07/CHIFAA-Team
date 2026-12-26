package tn.chifaa.api.service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Note donnée à une réponse du compagnon. */
public record ChatFeedbackDTO(@NotNull @Min(1) @Max(5) Integer rating) {
}
