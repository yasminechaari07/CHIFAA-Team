package tn.chifaa.api.service;

import java.util.List;

import tn.chifaa.api.service.dto.SheetApprovalDTO;
import tn.chifaa.api.service.dto.SheetEditDTO;
import tn.chifaa.api.service.dto.StaffSheetDTO;

/**
 * B2 : vie d'une fiche. Brouillon (équipe contenu), puis approbation ou retrait (relecteur).
 * Une fiche n'est visible par les utilisatrices qu'une fois approuvée.
 */
public interface SheetWorkflowService {

    /** @param status 'Draft', 'Clinically approved', 'Retired', ou null pour toutes */
    List<StaffSheetDTO> findSheets(String status);

    StaffSheetDTO findSheet(String contentId);

    /** Nouvelle fiche : toujours un brouillon, en version v1.0. */
    StaffSheetDTO create(SheetEditDTO sheet);

    /**
     * Modifie une fiche, toujours sous un nouveau numéro de version.
     * Un brouillon garde son identifiant (v1.0 devient v1.1). Une fiche déjà relue n'est pas
     * touchée : un nouveau brouillon est créé (v2.0), à faire approuver.
     */
    StaffSheetDTO update(String contentId, SheetEditDTO sheet);

    /** Approuve un brouillon ; l'ancienne version, s'il y en a une, est alors retirée. */
    StaffSheetDTO approve(String contentId, String reviewerId, SheetApprovalDTO approval);

    /** Refuse un brouillon ou retire une fiche publiée. */
    StaffSheetDTO retire(String contentId, String reviewerId);
}
