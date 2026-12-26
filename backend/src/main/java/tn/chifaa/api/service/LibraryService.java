package tn.chifaa.api.service;

import java.util.List;
import java.util.Optional;

import tn.chifaa.api.entity.KbItem;
import tn.chifaa.api.service.dto.SheetDTO;
import tn.chifaa.api.service.dto.SheetSummaryDTO;

/** Bibliothèque : seulement les fiches approuvées et non expirées. */
public interface LibraryService {

    /**
     * Filtres facultatifs, null = tous.
     *
     * @param query mots à trouver, tous présents dans le titre ou le texte
     */
    List<SheetSummaryDTO> findSheets(String topic, String language, String query);

    /** 404 si la fiche n'existe pas ou n'est pas visible. */
    SheetDTO findSheet(String contentId);

    /**
     * Fiche visible la plus proche d'un message du compagnon ; vide si rien ne correspond.
     *
     * @param language langue du message ; null ou 'Mixed' = toutes les fiches
     */
    Optional<KbItem> findAnswer(String message, String language);

    /** Faux si la fiche a été retirée ou a expiré. */
    boolean isVisible(String contentId);
}
