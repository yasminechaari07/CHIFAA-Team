package tn.chifaa.api.repository;

import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

import tn.chifaa.api.entity.User;

public interface UserRepository extends JpaRepository<User, String> {

    /**
     * Efface le compte. schema.sql efface avec lui identité, santé, conversations, jeu et enquêtes ;
     * consentements, demandes et événements de sécurité restent, sans lien avec la personne.
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from User u where u.userPid = :userPid")
    void deleteAccount(@Param("userPid") String userPid);

    // Statistiques (B7) : toujours des personnes différentes, jamais des lignes.

    @Query("select new tn.chifaa.api.repository.GroupCount(u.ageBand, count(u)) from User u group by u.ageBand")
    List<GroupCount> countByAgeBand();

    @Query("select new tn.chifaa.api.repository.GroupCount(u.preferredLanguage, count(u)) from User u"
            + " group by u.preferredLanguage")
    List<GroupCount> countByLanguage();

    @Query("select new tn.chifaa.api.repository.GroupCount(u.governorate, count(u)) from User u group by u.governorate")
    List<GroupCount> countByGovernorate();

    @Query("select new tn.chifaa.api.repository.GroupCount(c.consentPurpose, count(distinct c.user.userPid))"
            + " from Consent c where c.consentStatus = 'Given' and c.user is not null group by c.consentPurpose")
    List<GroupCount> countByGivenConsent();

    @Query("select new tn.chifaa.api.repository.GroupCount(r.recordType, count(distinct r.user.userPid))"
            + " from DataRequest r where r.user is not null group by r.recordType")
    List<GroupCount> countByRequestType();
}
