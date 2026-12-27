package tn.chifaa.api.service.dto;

/** Consentement, vu par son utilisatrice ou par le responsable des données. */
public record ConsentDTO(
        String consentId,
        /** null si le compte a été supprimé. */
        String userPid,
        String purpose,
        String version,
        /** 'Given', 'Withdrawn', 'Expired' */
        String status,
        String givenAt,
        String withdrawnAt
) {
}
