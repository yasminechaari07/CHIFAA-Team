package tn.chifaa.api.service.serviceImpl;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tn.chifaa.api.entity.KbItem;
import tn.chifaa.api.repository.KbItemRepository;
import tn.chifaa.api.service.LibraryService;
import tn.chifaa.api.service.SheetSearch;
import tn.chifaa.api.service.TextSearch;
import tn.chifaa.api.service.dto.SheetDTO;
import tn.chifaa.api.service.dto.SheetSummaryDTO;

@Service
@Transactional(readOnly = true)
public class LibraryServiceImpl implements LibraryService {

    private static final ZoneId TUNIS = ZoneId.of("Africa/Tunis");

    private final KbItemRepository kbItemRepository;

    public LibraryServiceImpl(KbItemRepository kbItemRepository) {
        this.kbItemRepository = kbItemRepository;
    }

    @Override
    public List<SheetSummaryDTO> findSheets(String topic, String language, String query) {
        return kbItemRepository.findVisible(today(), topic, language).stream()
                // En Java : SQLite ne sait pas ignorer les accents.
                .filter(item -> query == null
                        || TextSearch.matches(query, item.getTitle() + " " + item.getContentText()))
                .map(LibraryServiceImpl::toSummary).toList();
    }

    @Override
    public SheetDTO findSheet(String contentId) {
        return kbItemRepository.findVisibleById(today(), contentId).map(LibraryServiceImpl::toDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fiche introuvable"));
    }

    @Override
    public Optional<KbItem> findAnswer(String message, String language) {
        List<KbItem> sheets = kbItemRepository.findVisible(today(), null, null).stream()
                .filter(item -> isReadable(item.getLanguage(), language))
                // À égalité, la langue exacte du message passe devant.
                .sorted(Comparator.comparing((KbItem item) -> !item.getLanguage().equals(language)))
                .toList();
        return SheetSearch.best(message, sheets);
    }

    /** La darija et l'arabe standard s'écrivent pareil : leurs fiches sont cherchées ensemble. */
    private static boolean isReadable(String sheetLanguage, String messageLanguage) {
        return messageLanguage == null || "Mixed".equals(messageLanguage)
                || "French".equals(messageLanguage) == "French".equals(sheetLanguage);
    }

    @Override
    public boolean isVisible(String contentId) {
        return kbItemRepository.findVisibleById(today(), contentId).isPresent();
    }

    private static String today() {
        return LocalDate.now(TUNIS).toString();
    }

    private static SheetSummaryDTO toSummary(KbItem item) {
        return new SheetSummaryDTO(item.getContentId(), item.getTitle(), item.getTopic(),
                item.getLanguage(), item.getFictional());
    }

    private static SheetDTO toDto(KbItem item) {
        return new SheetDTO(item.getContentId(), item.getTitle(), item.getContentText(), item.getTopic(),
                item.getLanguage(), item.getSourceReference(), item.getReviewDate(), item.getExpiryDate(),
                item.getEvidenceLevel(), item.getContentVersion(), item.getFictional());
    }
}
