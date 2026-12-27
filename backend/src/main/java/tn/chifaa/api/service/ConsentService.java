package tn.chifaa.api.service;

import java.util.List;

import tn.chifaa.api.service.dto.ConsentDTO;

/** M7 : consentements de l'utilisatrice connectée. */
public interface ConsentService {

    /** Ses consentements, du plus ancien au plus récent, y compris ceux qui sont retirés. */
    List<ConsentDTO> findMine(String userPid);

    /** 404 si ce consentement n'est pas le sien ; 409 s'il n'est plus en cours. */
    ConsentDTO withdrawMine(String userPid, String consentId);
}
