package tn.chifaa.api.service.dto;

/** Connexion réussie : l'app ouvre l'espace du rôle ('Data steward', 'Clinical reviewer'...). */
public record StaffLoginResponseDTO(String accessToken, String staffId, String role) {
}
