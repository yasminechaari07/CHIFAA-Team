package tn.chifaa.api.service.dto;

/** Jeton à usage unique, à joindre à la création du compte. */
public record OtpVerifiedDTO(String verificationToken) {
}
