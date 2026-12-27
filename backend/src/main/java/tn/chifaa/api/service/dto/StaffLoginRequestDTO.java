package tn.chifaa.api.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 72 caractères : limite de BCrypt. */
public record StaffLoginRequestDTO(
        @NotBlank @Size(max = 100) String login,
        @NotBlank @Size(max = 72) String password
) {
}
