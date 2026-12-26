package tn.chifaa.api.service.dto;

/** Le code n'est jamais renvoyé à l'app : seulement sa durée de validité. */
public record OtpSentDTO(long expiresIn) {
}
