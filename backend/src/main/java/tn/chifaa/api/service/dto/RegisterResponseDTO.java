package tn.chifaa.api.service.dto;

import java.util.List;

/** Réponse à la création du compte : identifiant pseudonyme et finalités acceptées. */
public record RegisterResponseDTO(String userPid, List<String> consentPurposes) {
}
