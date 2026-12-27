package tn.chifaa.api.service.dto;

import java.util.List;

/** B4 : service de l'annuaire vu par l'équipe. */
public record StaffServiceDTO(
        String orgId,
        String name,
        String serviceType,
        String governorate,
        String address,
        String phone,
        List<String> languages,
        String cost,
        String verifiedDate,
        String verificationMethod,
        /** Vrai si la dernière vérification date de plus de 12 mois. */
        boolean verificationOverdue
) {
}
