package tn.chifaa.api.service.serviceImpl;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tn.chifaa.api.entity.Consent;
import tn.chifaa.api.entity.AccessLog;
import tn.chifaa.api.entity.Identity;
import tn.chifaa.api.entity.User;
import tn.chifaa.api.repository.AccessLogRepository;
import tn.chifaa.api.repository.ConsentRepository;
import tn.chifaa.api.repository.IdentityRepository;
import tn.chifaa.api.security.IdentityCrypto;
import tn.chifaa.api.service.AccessLogService;
import tn.chifaa.api.service.DataStewardService;
import tn.chifaa.api.service.dto.AccessLogDTO;
import tn.chifaa.api.service.dto.AccessLogPageDTO;
import tn.chifaa.api.service.dto.ConsentDTO;
import tn.chifaa.api.service.dto.IdentityDTO;
import tn.chifaa.api.service.dto.IdentitySummaryDTO;

@Service
@Transactional
public class DataStewardServiceImpl implements DataStewardService {

    private static final String PURPOSE = "Support";
    private static final int LOG_PAGE_SIZE = 50;

    private final ConsentRepository consentRepository;
    private final AccessLogRepository accessLogRepository;
    private final IdentityRepository identityRepository;
    private final IdentityCrypto crypto;
    private final AccessLogService accessLogService;

    public DataStewardServiceImpl(ConsentRepository consentRepository, AccessLogRepository accessLogRepository, IdentityRepository identityRepository,
                                  IdentityCrypto crypto, AccessLogService accessLogService) {
        this.consentRepository = consentRepository;
        this.accessLogRepository = accessLogRepository;
        this.identityRepository = identityRepository;
        this.crypto = crypto;
        this.accessLogService = accessLogService;
    }

    @Override
    public List<ConsentDTO> findConsents(String staffId) {
        accessLogService.record(staffId, "consents", AccessLogService.WHOLE_LIST, "Read", PURPOSE);
        return consentRepository.findAll().stream()
                .sorted(Comparator.comparing(Consent::getGivenAt).thenComparing(Consent::getConsentId).reversed())
                .map(DataStewardServiceImpl::toDto).toList();
    }

    @Override
    public ConsentDTO withdrawConsent(String staffId, String consentId) {
        Consent consent = consentRepository.findById(consentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Consentement introuvable"));
        if (!"Given".equals(consent.getConsentStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce consentement n'est plus en cours");
        }
        consent.setConsentStatus("Withdrawn");
        consent.setWithdrawnAt(Instant.now().truncatedTo(ChronoUnit.SECONDS).toString());
        accessLogService.record(staffId, "consents", consentId, "Edit", PURPOSE);
        return toDto(consent);
    }

    @Override
    @Transactional(readOnly = true)
    public AccessLogPageDTO findAccessLog(String staffId, String action, String recordRef, String from, int page) {
        Page<AccessLog> found = accessLogRepository.search(staffId, action, recordRef, checkedDate(from),
                PageRequest.of(Math.max(page, 0), LOG_PAGE_SIZE));
        return new AccessLogPageDTO(found.getTotalElements(), found.stream()
                .map(line -> new AccessLogDTO(line.getStaff().getStaffId(), line.getTableName(),
                        line.getRecordRef(), line.getAction(), line.getPurpose(), line.getAccessedAt()))
                .toList(), accessLogRepository.findStaffIds());
    }

    private static String checkedDate(String date) {
        try {
            return date == null ? null : Instant.parse(date).truncatedTo(ChronoUnit.SECONDS).toString();
        } catch (DateTimeParseException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Date non valable");
        }
    }

    @Override
    public List<IdentitySummaryDTO> findIdentities(String staffId) {
        accessLogService.record(staffId, "identities", AccessLogService.WHOLE_LIST, "Read", PURPOSE);
        return identityRepository.findAll().stream()
                .sorted(Comparator.comparing(Identity::getCreatedAt).reversed())
                .map(identity -> new IdentitySummaryDTO(identity.getIdentityRecordId(),
                        pidOf(identity.getUser()), identity.getCreatedAt()))
                .toList();
    }

    @Override
    public IdentityDTO findIdentity(String staffId, String identityId) {
        Identity identity = getIdentity(identityId);
        accessLogService.record(staffId, "identities", identityId, "Read", PURPOSE);
        return new IdentityDTO(crypto.decrypt(identity.getPhoneNumberEnc()),
                identity.getDisplayNameEnc() == null ? "" : crypto.decrypt(identity.getDisplayNameEnc()));
    }

    @Override
    public IdentityDTO updateIdentity(String staffId, String identityId, IdentityDTO update) {
        Identity identity = getIdentity(identityId);
        String phoneHash = crypto.hash(update.phone());
        if (!phoneHash.equals(identity.getPhoneHash()) && identityRepository.existsByPhoneHash(phoneHash)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce numéro a déjà un compte");
        }
        String nickname = update.nickname() == null ? "" : update.nickname().trim();
        identity.setPhoneNumberEnc(crypto.encrypt(update.phone()));
        identity.setPhoneHash(phoneHash);
        identity.setDisplayNameEnc(nickname.isEmpty() ? null : crypto.encrypt(nickname));
        accessLogService.record(staffId, "identities", identityId, "Edit", PURPOSE);
        return new IdentityDTO(update.phone(), nickname);
    }

    private Identity getIdentity(String identityId) {
        return identityRepository.findById(identityId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Identité introuvable"));
    }

    private static String pidOf(User user) {
        return user == null ? null : user.getUserPid();
    }

    private static ConsentDTO toDto(Consent consent) {
        return new ConsentDTO(consent.getConsentId(), pidOf(consent.getUser()), consent.getConsentPurpose(),
                consent.getConsentVersion(), consent.getConsentStatus(), consent.getGivenAt(),
                consent.getWithdrawnAt());
    }
}
