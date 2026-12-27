package tn.chifaa.api.service.dto;

import java.util.List;

/** Une page du journal d'accès. */
public record AccessLogPageDTO(
        /** Nombre de lignes qui correspondent aux filtres, toutes pages comprises. */
        long total,
        List<AccessLogDTO> lines,
        /** Codes présents dans le journal, pour le filtre par personne. */
        List<String> staffIds
) {
}
