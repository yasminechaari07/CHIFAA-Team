package tn.chifaa.api.service.dto;

/** B2 : fiche vue par l'équipe, quel que soit son statut. */
public record StaffSheetDTO(
        String contentId,
        String title,
        String topic,
        String language,
        String contentText,
        String sourceReference,
        String evidenceLevel,
        String contentVersion,
        /** 'Draft', 'Clinically approved', 'Retired' */
        String status,
        String reviewDate,
        String expiryDate,
        /** Code du relecteur, ex. 'CR-01' ; null si la fiche n'a pas été relue. */
        String reviewerId,
        /** Version plus récente de cette fiche, ou null. */
        String supersededBy
) {
}
