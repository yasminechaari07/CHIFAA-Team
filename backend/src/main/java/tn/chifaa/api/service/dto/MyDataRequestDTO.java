package tn.chifaa.api.service.dto;

/** Demande vue par l'utilisatrice : sans le code du membre de l'équipe. */
public record MyDataRequestDTO(
        String requestId,
        String type,
        /** 'PENDING', 'IN_PROGRESS', 'CLOSED' */
        String status,
        String receivedAt,
        /** Vrai dès qu'un membre de l'équipe s'en occupe. */
        boolean inProgress,
        /** null tant que la demande est ouverte. */
        String closedAt,
        String outcome
) {
}
