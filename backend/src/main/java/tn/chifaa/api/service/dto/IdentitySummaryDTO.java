package tn.chifaa.api.service.dto;

/** Identité sans donnée déchiffrée : ce que montre la liste. */
public record IdentitySummaryDTO(String identityId, String userPid, String createdAt) {
}
