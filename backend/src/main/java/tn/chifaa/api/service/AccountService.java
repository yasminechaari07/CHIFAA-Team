package tn.chifaa.api.service;

import tn.chifaa.api.service.dto.AccountDTO;
import tn.chifaa.api.service.dto.RegisterRequestDTO;
import tn.chifaa.api.service.dto.RegisterResponseDTO;

public interface AccountService {

    /** Crée le compte en une seule transaction : users, identities et consents. */
    RegisterResponseDTO register(RegisterRequestDTO request);

    /** Vérifie le code SMS et renvoie un jeton de connexion ; 404 si le numéro n'a pas de compte. */
    String login(String phone, String code);

    AccountDTO findAccount(String userPid);
}
