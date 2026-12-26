package tn.chifaa.api.service.dto;

import java.util.List;

/** Service de l'annuaire. Un champ null n'est pas renseigné dans la base. */
public record ServiceDTO(
        String orgId,
        String name,
        String serviceType,
        String governorate,
        String address,
        String phone,
        /** 'Darija', 'French', 'MSA' ; vide si inconnues. */
        List<String> languages,
        /** 'Free', 'Covered by CNAM', 'Paid', 'Unknown' */
        String cost,
        /** Dernière vérification, 'AAAA-MM-JJ'. */
        String verifiedDate
) {
}
