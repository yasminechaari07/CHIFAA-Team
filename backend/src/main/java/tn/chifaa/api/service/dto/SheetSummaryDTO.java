package tn.chifaa.api.service.dto;

/** Fiche dans la liste de la bibliothèque, sans son texte. */
public record SheetSummaryDTO(
        String contentId,
        String title,
        String topic,
        String language,
        /** Vrai : l'app affiche « Contenu fictif – non validé ». */
        Boolean fictional
) {
}
