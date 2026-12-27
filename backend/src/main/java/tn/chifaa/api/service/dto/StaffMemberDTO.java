package tn.chifaa.api.service.dto;

/** Compte de l'équipe vu par l'admin. L'empreinte du mot de passe n'est jamais envoyée. */
public record StaffMemberDTO(
        String staffId,
        String login,
        /** 'Data steward', 'Clinical reviewer', 'Safety reviewer', 'Content team', 'Admin' */
        String role,
        boolean active,
        String createdAt
) {
}
