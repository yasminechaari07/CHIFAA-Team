package tn.chifaa.api.service.dto;

/** Demande d'une utilisatrice sur ses données, ou incident. */
public record DataRequestDTO(
        String requestId,
        String userPid,
        /** 'Access request', 'Rectification', 'Deletion request', 'Consent withdrawal', 'Incident / breach' */
        String type,
        /** 'PENDING', 'IN_PROGRESS', 'CLOSED' */
        String status,
        String receivedAt,
        /** null tant que la demande est ouverte. */
        String closedAt,
        String handledBy,
        String outcome,
        /** Autorité de protection des données prévenue (incidents seulement). */
        boolean inpdpNotified
) {
}
