package tn.chifaa.api.service.dto;

/** Conversation qui vient d'être ouverte, avec l'avis à afficher avant le premier message. */
public record NewChatSessionDTO(String sessionId, String startedAt, String privacyNotice) {
}
