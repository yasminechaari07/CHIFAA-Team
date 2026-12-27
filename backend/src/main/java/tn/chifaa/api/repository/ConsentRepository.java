package tn.chifaa.api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import tn.chifaa.api.entity.Consent;

public interface ConsentRepository extends JpaRepository<Consent, String> {

    /** Plus grand identifiant 'CS-00042' existant, ou null si la table est vide. */
    @Query("select max(c.consentId) from Consent c")
    String findMaxConsentId();

    List<Consent> findByUserUserPid(String userPid);

    /** Du plus ancien au plus récent. */
    List<Consent> findByUserUserPidOrderByGivenAtAscConsentIdAsc(String userPid);

    /** Vide si le consentement n'existe pas ou appartient à une autre utilisatrice. */
    Optional<Consent> findByConsentIdAndUserUserPid(String consentId, String userPid);

    /** Consentement le plus récent pour une finalité. */
    Optional<Consent> findFirstByUserUserPidAndConsentPurposeOrderByGivenAtDescConsentIdDesc(
            String userPid, String consentPurpose);
}
