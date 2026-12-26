package tn.chifaa.api.service.dto;

import java.util.List;

/** Compte connecté : profil et finalités dont le consentement est en cours ('Given'). */
public record AccountDTO(UserDTO user, List<String> consentPurposes) {
}
