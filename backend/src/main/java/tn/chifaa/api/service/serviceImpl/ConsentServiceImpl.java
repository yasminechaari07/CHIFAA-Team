package tn.chifaa.api.service.serviceImpl;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tn.chifaa.api.entity.Consent;
import tn.chifaa.api.repository.ConsentRepository;
import tn.chifaa.api.service.ConsentService;
import tn.chifaa.api.service.dto.ConsentDTO;

@Service
@Transactional
public class ConsentServiceImpl implements ConsentService {

    private final ConsentRepository consentRepository;

    public ConsentServiceImpl(ConsentRepository consentRepository) {
        this.consentRepository = consentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConsentDTO> findMine(String userPid) {
        return consentRepository.findByUserUserPidOrderByGivenAtAscConsentIdAsc(userPid).stream()
                .map(ConsentServiceImpl::toDto).toList();
    }

    @Override
    public ConsentDTO withdrawMine(String userPid, String consentId) {
        Consent consent = consentRepository.findByConsentIdAndUserUserPid(consentId, userPid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Consentement introuvable"));
        withdraw(consent);
        return toDto(consent);
    }

    /** Même règle pour l'utilisatrice et pour le responsable des données. À appeler dans une transaction. */
    static void withdraw(Consent consent) {
        if (!"Given".equals(consent.getConsentStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce consentement n'est plus en cours");
        }
        consent.setConsentStatus("Withdrawn");
        consent.setWithdrawnAt(Instant.now().truncatedTo(ChronoUnit.SECONDS).toString());
    }

    static ConsentDTO toDto(Consent consent) {
        return new ConsentDTO(consent.getConsentId(),
                consent.getUser() == null ? null : consent.getUser().getUserPid(), consent.getConsentPurpose(),
                consent.getConsentVersion(), consent.getConsentStatus(), consent.getGivenAt(),
                consent.getWithdrawnAt());
    }
}
