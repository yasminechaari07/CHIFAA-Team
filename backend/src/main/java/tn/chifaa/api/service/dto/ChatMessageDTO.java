package tn.chifaa.api.service.dto;

public record ChatMessageDTO(
        String messageId,
        /** 'User', 'AI', 'Human reviewer' */
        String senderRole,
        String messageTimestamp,
        String messageText,
        /** 'Darija', 'French', 'MSA', 'Mixed' ; null = inconnue. */
        String detectedLanguage,
        /** Sujet des fiches ; null = inconnu. */
        String topicTag,
        /** Vrai : message de l'utilisatrice qui signale une détresse ; la réponse suit. */
        Boolean distressFlag,
        /** Fiche utilisée pour la réponse ; null = aucune, ou fiche qui n'est plus visible. */
        String contentId,
        /** Vrai : aucune fiche trouvée, l'annuaire est proposé. */
        Boolean directorySuggested,
        /** Note de 1 à 5 ; null = pas encore notée. */
        Integer userFeedback
) {
}
