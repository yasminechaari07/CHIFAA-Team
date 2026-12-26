package tn.chifaa.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import tn.chifaa.api.entity.Consent;

public interface ConsentRepository extends JpaRepository<Consent, String> {

    /** Plus grand identifiant 'CS-00042' existant, ou null si la table est vide. */
    @Query("select max(c.consentId) from Consent c")
    String findMaxConsentId();

    List<Consent> findByUserUserPid(String userPid);
}
