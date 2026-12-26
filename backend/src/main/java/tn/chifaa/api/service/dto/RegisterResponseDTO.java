package tn.chifaa.api.service.dto;

import java.util.List;

/** Réponse à la création du compte : identifiant pseudonyme, finalités acceptées et jeton de connexion. */
public record RegisterResponseDTO(String userPid, List<String> consentPurposes, String accessToken) {
}
