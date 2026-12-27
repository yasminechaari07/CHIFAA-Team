package tn.chifaa.api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import tn.chifaa.api.entity.KbItem;

public interface KbItemRepository extends JpaRepository<KbItem, String> {

    /**
     * Seule règle de visibilité des fiches, à reprendre dans toute requête pour les utilisatrices :
     * approuvée, et sans date d'expiration ou avec une date qui n'est pas passée.
     */
    String VISIBLE = "k.approvalStatus = 'Clinically approved'"
            + " and (k.expiryDate is null or k.expiryDate >= :today)";

    /** Fiches visibles ; un filtre null est ignoré. */
    @Query("select k from KbItem k where " + VISIBLE
            + " and (:topic is null or k.topic = :topic)"
            + " and (:language is null or k.language = :language)"
            + " order by k.contentId")
    List<KbItem> findVisible(@Param("today") String today, @Param("topic") String topic,
                             @Param("language") String language);

    /** Vide si la fiche n'existe pas ou n'est pas visible. */
    @Query("select k from KbItem k where " + VISIBLE + " and k.contentId = :contentId")
    Optional<KbItem> findVisibleById(@Param("today") String today, @Param("contentId") String contentId);

    /** Toutes les fiches d'un statut, pour l'équipe seulement ; un filtre null est ignoré. */
    @Query("select k from KbItem k where (:status is null or k.approvalStatus = :status) order by k.contentId desc")
    List<KbItem> findForStaff(@Param("status") String status);

    /** Anciennes versions remplacées par cette fiche. */
    List<KbItem> findBySupersededByContentId(String contentId);

    /** Plus grand identifiant 'KB-0042' existant, ou null si la table est vide. */
    @Query("select max(k.contentId) from KbItem k")
    String findMaxContentId();
}
