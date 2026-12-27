package tn.chifaa.api.service.dto;

/** B3 : événement de sécurité. L'utilisatrice est désignée par son identifiant pseudonyme. */
public record SafetyEventDTO(
        String eventId,
        /** null si le compte a été supprimé. */
        String userPid,
        String triggerType,
        /** 'Low', 'Medium', 'High', 'Critical' */
        String severity,
        /** 'Open', 'In progress', 'Resolved', 'Closed' */
        String status,
        /** Code du référent, ex. 'SR-01', ou null. */
        String reviewerId,
        /** 'Resource shared', 'Human contacted', 'Referral', 'None needed', ou null. */
        String actionTaken,
        String flaggedAt,
        String resolvedAt,
        /** Délai de résolution en minutes ; null tant que l'événement n'est pas résolu. */
        Long resolutionMinutes
) {
}
