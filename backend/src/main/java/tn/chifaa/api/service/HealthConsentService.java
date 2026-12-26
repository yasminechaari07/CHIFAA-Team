package tn.chifaa.api.service;

import tn.chifaa.api.entity.Consent;

public interface HealthConsentService {

    /**
     * À appeler avant toute lecture ou écriture de données de santé : 403 si le consentement
     * santé le plus récent n'est pas 'Given'. Renvoie ce consentement.
     */
    Consent requireGiven(String userPid);
}
