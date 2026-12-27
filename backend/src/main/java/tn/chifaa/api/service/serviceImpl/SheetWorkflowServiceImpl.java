package tn.chifaa.api.service.serviceImpl;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tn.chifaa.api.entity.KbItem;
import tn.chifaa.api.repository.KbItemRepository;
import tn.chifaa.api.repository.StaffRepository;
import tn.chifaa.api.service.SheetWorkflowService;
import tn.chifaa.api.service.dto.SheetApprovalDTO;
import tn.chifaa.api.service.dto.SheetEditDTO;
import tn.chifaa.api.service.dto.StaffSheetDTO;

@Service
@Transactional
public class SheetWorkflowServiceImpl implements SheetWorkflowService {

    private static final String DRAFT = "Draft";
    private static final String APPROVED = "Clinically approved";
    private static final String RETIRED = "Retired";
    /** PROVISOIRE, comme dans data.sql : une des 5 valeurs du catalogue (AT-044). */
    private static final String SOURCE_TYPE = "TMP-SOURCE";
    private static final ZoneId TUNIS = ZoneId.of("Africa/Tunis");

    private final KbItemRepository kbItemRepository;
    private final StaffRepository staffRepository;

    public SheetWorkflowServiceImpl(KbItemRepository kbItemRepository, StaffRepository staffRepository) {
        this.kbItemRepository = kbItemRepository;
        this.staffRepository = staffRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StaffSheetDTO> findSheets(String status) {
        return kbItemRepository.findForStaff(status).stream().map(SheetWorkflowServiceImpl::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StaffSheetDTO findSheet(String contentId) {
        return toDto(getSheet(contentId));
    }

    @Override
    public StaffSheetDTO create(SheetEditDTO sheet) {
        return toDto(newDraft(sheet, "v1.0"));
    }

    @Override
    public StaffSheetDTO update(String contentId, SheetEditDTO sheet) {
        KbItem item = getSheet(contentId);
        if (item.getSupersededBy() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette fiche a déjà une version plus récente");
        }
        int[] version = versionOf(item);
        if (DRAFT.equals(item.getApprovalStatus())) {
            copy(sheet, item);
            item.setContentVersion("v" + version[0] + "." + (version[1] + 1));
            return toDto(item);
        }
        // L'ancienne version reste publiée jusqu'à l'approbation de la nouvelle.
        KbItem next = newDraft(sheet, "v" + (version[0] + 1) + ".0");
        item.setSupersededBy(next);
        return toDto(next);
    }

    @Override
    public StaffSheetDTO approve(String contentId, String reviewerId, SheetApprovalDTO approval) {
        KbItem item = getSheet(contentId);
        if (!DRAFT.equals(item.getApprovalStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Seul un brouillon peut être approuvé");
        }
        if (!item.getContentVersion().equals(approval.contentVersion())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La fiche a été modifiée depuis votre lecture");
        }
        LocalDate today = LocalDate.now(TUNIS);
        if (approval.reviewDate().isAfter(today) || !approval.expiryDate().isAfter(today)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La revue ne peut pas être future, et l'expiration doit être après aujourd'hui");
        }
        item.setApprovalStatus(APPROVED);
        item.setClinicalReviewer(staffRepository.getReferenceById(reviewerId));
        item.setReviewDate(approval.reviewDate().toString());
        item.setExpiryDate(approval.expiryDate().toString());
        for (KbItem old : kbItemRepository.findBySupersededByContentId(contentId)) {
            old.setApprovalStatus(RETIRED);
        }
        return toDto(item);
    }

    @Override
    public StaffSheetDTO retire(String contentId, String reviewerId) {
        KbItem item = getSheet(contentId);
        if (RETIRED.equals(item.getApprovalStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette fiche est déjà retirée");
        }
        if (DRAFT.equals(item.getApprovalStatus())) {
            // Nouvelle version refusée : l'ancienne redevient la plus récente et peut être modifiée.
            for (KbItem old : kbItemRepository.findBySupersededByContentId(contentId)) {
                old.setSupersededBy(null);
            }
        }
        item.setApprovalStatus(RETIRED);
        item.setClinicalReviewer(staffRepository.getReferenceById(reviewerId));
        return toDto(item);
    }

    private KbItem newDraft(SheetEditDTO sheet, String version) {
        String max = kbItemRepository.findMaxContentId();
        int number = max == null ? 1 : Integer.parseInt(max.substring(3)) + 1;
        KbItem item = new KbItem();
        item.setContentId(String.format("KB-%04d", number));
        copy(sheet, item);
        item.setSourceType(SOURCE_TYPE);
        item.setContentVersion(version);
        item.setApprovalStatus(DRAFT);
        // Démonstration : l'app affiche « Contenu fictif » sur toutes les fiches.
        item.setFictional(true);
        // Enregistrée tout de suite : l'ancienne version peut alors pointer vers elle.
        return kbItemRepository.saveAndFlush(item);
    }

    private static void copy(SheetEditDTO sheet, KbItem item) {
        item.setTitle(sheet.title().trim());
        item.setTopic(sheet.topic());
        item.setLanguage(sheet.language());
        item.setContentText(sheet.contentText().trim());
        item.setSourceReference(sheet.sourceReference().trim());
        item.setEvidenceLevel(sheet.evidenceLevel());
    }

    /** 'v1.2' donne {1, 2}. */
    private static int[] versionOf(KbItem item) {
        String[] parts = item.getContentVersion().substring(1).split("\\.");
        return new int[] {Integer.parseInt(parts[0]), Integer.parseInt(parts[1])};
    }

    private KbItem getSheet(String contentId) {
        return kbItemRepository.findById(contentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fiche introuvable"));
    }

    private static StaffSheetDTO toDto(KbItem item) {
        return new StaffSheetDTO(item.getContentId(), item.getTitle(), item.getTopic(), item.getLanguage(),
                item.getContentText(), item.getSourceReference(), item.getEvidenceLevel(),
                item.getContentVersion(), item.getApprovalStatus(), item.getReviewDate(), item.getExpiryDate(),
                item.getClinicalReviewer() == null ? null : item.getClinicalReviewer().getStaffId(),
                item.getSupersededBy() == null ? null : item.getSupersededBy().getContentId());
    }
}
