package tn.chifaa.api.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Message écrit par l'utilisatrice. */
public record ChatMessageRequestDTO(@NotBlank @Size(max = 1000) String text) {
}
