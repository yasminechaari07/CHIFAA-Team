package tn.chifaa.api.service.dto;

/** Ligne du journal : qui a consulté ou modifié quoi, quand et pourquoi. */
public record AccessLogDTO(
        String staffId,
        String tableName,
        String recordRef,
        String action,
        String purpose,
        String accessedAt
) {
}
