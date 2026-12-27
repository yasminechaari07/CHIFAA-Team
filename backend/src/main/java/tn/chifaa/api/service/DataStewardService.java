package tn.chifaa.api.service;

import java.util.List;

import tn.chifaa.api.service.dto.AccessLogPageDTO;
import tn.chifaa.api.service.dto.ConsentDTO;
import tn.chifaa.api.service.dto.IdentityDTO;
import tn.chifaa.api.service.dto.IdentitySummaryDTO;

/** Espace du responsable des données. staffId est la personne connectée, pour le journal d'accès. */
public interface DataStewardService {

    /** Du plus récent au plus ancien. */
    List<ConsentDTO> findConsents(String staffId);

    /** Enregistre le retrait demandé par une utilisatrice ; 409 s'il n'est pas en cours. */
    ConsentDTO withdrawConsent(String staffId, String consentId);

    /**
     * B6 : une page du journal, du plus récent au plus ancien. Un filtre null est ignoré.
     *
     * @param from date ISO 8601 en UTC ; 400 si elle n'est pas valable
     */
    AccessLogPageDTO findAccessLog(String staffId, String action, String recordRef, String from, int page);

    /** Liste pseudonyme : rien n'est déchiffré. */
    List<IdentitySummaryDTO> findIdentities(String staffId);

    /** Déchiffre une seule identité ; chaque consultation est notée dans le journal. */
    IdentityDTO findIdentity(String staffId, String identityId);

    /** Rectifie le numéro ou le surnom ; 409 si le numéro appartient à un autre compte. */
    IdentityDTO updateIdentity(String staffId, String identityId, IdentityDTO identity);
}
