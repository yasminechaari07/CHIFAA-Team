package tn.chifaa.api.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record OtpVerifyRequestDTO(
        @NotBlank @Pattern(regexp = "\\+[0-9]{8,15}") String phone,
        @NotBlank @Pattern(regexp = "[0-9]{6}") String code
) {
}
