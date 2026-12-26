package tn.chifaa.api.service.dto;

/** Jeton à envoyer ensuite dans l'en-tête « Authorization: Bearer ... ». */
public record LoginResponseDTO(String accessToken) {
}
