package tn.chifaa.api.service;

import tn.chifaa.api.service.dto.RegisterRequestDTO;
import tn.chifaa.api.service.dto.RegisterResponseDTO;

public interface AccountService {

    /** Crée le compte en une seule transaction : users, identities et consents. */
    RegisterResponseDTO register(RegisterRequestDTO request);
}
