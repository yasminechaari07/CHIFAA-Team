package tn.chifaa.api.service.dto;

/** Conversation avec le compagnon. */
public record ChatSessionDTO(
        String sessionId,
        String startedAt,
        /** Premier message, pour reconnaître la conversation. */
        String firstMessage
) {
}
