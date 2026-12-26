package tn.chifaa.api.controller;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import tn.chifaa.api.entity.Consent;
import tn.chifaa.api.entity.User;
import tn.chifaa.api.repository.ConsentRepository;
import tn.chifaa.api.repository.UserRepository;

/** Base des tests de l'espace santé : deux comptes fictifs, sans consentement santé au départ. */
@SpringBootTest
@AutoConfigureMockMvc
abstract class HealthTestBase {

    static final String AMEL = "pid-fictif-amel";
    static final String SONIA = "pid-fictif-sonia";

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) throws Exception {
        Path db = Files.createTempFile("chifaa-health-test", ".db");
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + db + "?foreign_keys=on");
        registry.add("chifaa.crypto.aes-key", () -> "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=");
        registry.add("chifaa.crypto.hmac-key", () -> "ZmVkY2JhOTg3NjU0MzIxMGZlZGNiYTk4NzY1NDMyMTA=");
        registry.add("chifaa.jwt.key", () -> "YWJjZGVmMDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODk=");
    }

    @Autowired MockMvc mvc;
    @Autowired UserRepository userRepository;
    @Autowired ConsentRepository consentRepository;

    @BeforeEach
    void twoAccountsWithoutHealthConsent() {
        consentRepository.deleteAll();
        userRepository.deleteAll();
        addUser(AMEL);
        addUser(SONIA);
        addConsent("CS-00001", AMEL, "Service use", "Given", "2026-01-01T10:00:00Z");
        addConsent("CS-00002", SONIA, "Service use", "Given", "2026-01-01T10:00:00Z");
    }

    private void addUser(String userPid) {
        User user = new User();
        user.setUserPid(userPid);
        user.setAgeBand("40\u201349");
        user.setGovernorate("TN-51");
        user.setPreferredLanguage("Darija");
        user.setAgeConfirmed18plus(true);
        user.setRegistrationDate("2026-01-01");
        userRepository.save(user);
    }

    void addConsent(String id, String userPid, String purpose, String status, String givenAt) {
        Consent consent = new Consent();
        consent.setConsentId(id);
        consent.setUser(userRepository.findById(userPid).orElseThrow());
        consent.setConsentPurpose(purpose);
        consent.setConsentVersion("v0.1");
        consent.setConsentStatus(status);
        consent.setGivenAt(givenAt);
        consent.setWithdrawnAt(status.equals("Withdrawn") ? givenAt : null);
        consent.setCaptureMethod("In-app");
        consentRepository.save(consent);
    }
}
