package tn.chifaa.api.service.dto;

import java.util.Map;

/**
 * Statistiques sur des personnes, par code de la base (ex. 'TN-11' → 12).
 * Un groupe absent est masqué : il est trop petit, ou il permettrait d'en déduire un petit.
 */
public record StatisticsDTO(
        /** null s'il y a moins de 5 utilisatrices : tout est alors masqué. */
        Long users,
        Map<String, Long> ageBands,
        Map<String, Long> languages,
        Map<String, Long> governorates,
        /** Utilisatrices dont l'accord est en cours, par finalité. */
        Map<String, Long> consents,
        /** Utilisatrices ayant fait au moins une demande, par type. */
        Map<String, Long> requests
) {
}
