package tn.chifaa.api.service;

import tn.chifaa.api.service.dto.StaffLoginResponseDTO;

/** B1 : comptes du personnel. */
public interface StaffAccountService {

    /**
     * Vérifie l'identifiant et le mot de passe.
     * Erreurs : 401 identifiants incorrects, 403 rôle sans espace, 429 trop d'essais.
     */
    StaffLoginResponseDTO login(String login, String password);
}
