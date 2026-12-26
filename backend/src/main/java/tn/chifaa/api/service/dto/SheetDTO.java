package tn.chifaa.api.service.dto;

/** Fiche complète de la bibliothèque. */
public record SheetDTO(
        String contentId,
        String title,
        String contentText,
        String topic,
        String language,
        String sourceReference,
        String reviewDate,
        /** null = sans date d'expiration. */
        String expiryDate,
        /** 'High', 'Moderate', 'Low', 'Expert opinion' ; null = non précisé. */
        String evidenceLevel,
        String contentVersion,
        /** Vrai : l'app affiche « Contenu fictif – non validé ». */
        Boolean fictional
) {
}
