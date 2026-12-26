package tn.chifaa.api.service;

import java.util.List;

import tn.chifaa.api.service.dto.HealthCheckinDTO;

/** Bilans des effets secondaires. Tout exige le consentement santé (403 sinon). */
public interface HealthCheckinService {

    HealthCheckinDTO create(String userPid, HealthCheckinDTO checkin);

    /** Du plus ancien au plus récent. */
    List<HealthCheckinDTO> findHistory(String userPid);
}
