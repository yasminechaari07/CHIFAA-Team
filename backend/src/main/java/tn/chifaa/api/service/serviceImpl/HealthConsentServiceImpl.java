package tn.chifaa.api.service.serviceImpl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tn.chifaa.api.entity.Consent;
import tn.chifaa.api.repository.ConsentRepository;
import tn.chifaa.api.service.HealthConsentService;

@Service
public class HealthConsentServiceImpl implements HealthConsentService {

    private final ConsentRepository consentRepository;

    public HealthConsentServiceImpl(ConsentRepository consentRepository) {
        this.consentRepository = consentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Consent requireGiven(String userPid) {
        return consentRepository
                .findFirstByUserUserPidAndConsentPurposeOrderByGivenAtDescConsentIdDesc(
                        userPid, AccountServiceImpl.HEALTH_DATA)
                .filter(consent -> "Given".equals(consent.getConsentStatus()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Consentement santé absent"));
    }
}
