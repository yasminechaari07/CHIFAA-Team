package tn.chifaa.api.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;

import tn.chifaa.api.entity.Consent;
import tn.chifaa.api.entity.Identity;
import tn.chifaa.api.repository.ConsentRepository;
import tn.chifaa.api.repository.IdentityRepository;
import tn.chifaa.api.repository.UserRepository;
import tn.chifaa.api.security.IdentityCrypto;
import tn.chifaa.api.service.dto.RegisterRequestDTO;
import tn.chifaa.api.service.dto.RegisterResponseDTO;

/** Création du compte sur une base SQLite temporaire, avec des données fictives. */
@SpringBootTest
class AccountServiceTest {

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) throws Exception {
        Path db = Files.createTempFile("chifaa-test", ".db");
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + db + "?foreign_keys=on");
        // Clés de test uniquement (32 octets chacune), jamais utilisées ailleurs.
        registry.add("chifaa.crypto.aes-key", () -> "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=");
        registry.add("chifaa.crypto.hmac-key", () -> "ZmVkY2JhOTg3NjU0MzIxMGZlZGNiYTk4NzY1NDMyMTA=");
        registry.add("chifaa.jwt.key", () -> "YWJjZGVmMDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODk=");
    }

    @Autowired AccountService accountService;
    @Autowired UserRepository userRepository;
    @Autowired IdentityRepository identityRepository;
    @Autowired ConsentRepository consentRepository;
    @Autowired IdentityCrypto crypto;
    @Autowired OtpService otpService;
    /** Remplace l'envoi à l'émulateur : le test lit le code dans le texte du SMS. */
    @MockitoBean SmsService smsService;

    @BeforeEach
    void emptyTables() {
        when(smsService.send(anyString())).thenReturn(true);
        consentRepository.deleteAll();
        identityRepository.deleteAll();
        userRepository.deleteAll();
    }

    /** Demande un code, le lit dans le SMS et le vérifie : renvoie le jeton de vérification. */
    private String verifiedToken(String phone) {
        otpService.sendCode(phone);
        ArgumentCaptor<String> sms = ArgumentCaptor.forClass(String.class);
        verify(smsService, org.mockito.Mockito.atLeastOnce()).send(sms.capture());
        String code = sms.getValue().replaceAll(".*est ([0-9]{6}).*", "$1");
        return otpService.verifyCode(phone, code);
    }

    private RegisterRequestDTO request(String phone, boolean health, boolean survey, String version) {
        return new RegisterRequestDTO(phone, verifiedToken(phone), "Amel", true, "40\u201349", "TN-51", "Darija",
                version, true, health, survey);
    }

    @Test
    void createsUserIdentityAndConsentsTogether() {
        RegisterResponseDTO response = accountService.register(request("+21600000001", true, false, "v0.1"));

        assertTrue(userRepository.existsById(response.userPid()));
        assertEquals(List.of("Service use", "Health data"), response.consentPurposes());

        Identity identity = identityRepository.findAll().get(0);
        assertEquals(response.userPid(), identity.getUser().getUserPid());
        // Le numéro n'est jamais stocké en clair.
        assertNotEquals("+21600000001",
                new String(identity.getPhoneNumberEnc(), StandardCharsets.UTF_8));
        assertEquals("+21600000001", crypto.decrypt(identity.getPhoneNumberEnc()));
        assertEquals("Amel", crypto.decrypt(identity.getDisplayNameEnc()));
        assertEquals(64, identity.getPhoneHash().length());
        assertEquals(crypto.hash("+21600000001"), identity.getPhoneHash());

        List<Consent> consents = consentRepository.findByUserUserPid(response.userPid());
        assertEquals(2, consents.size());
        for (Consent consent : consents) {
            assertTrue(consent.getConsentId().matches("CS-[0-9]{5}"));
            assertEquals("Given", consent.getConsentStatus());
            assertEquals("v0.1", consent.getConsentVersion());
            assertEquals("In-app", consent.getCaptureMethod());
            assertTrue(consent.getGivenAt().matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}Z"));
        }
    }

    @Test
    void encryptingTwiceGivesDifferentBytes() {
        // Nonce aléatoire : deux chiffrements du même numéro ne se ressemblent pas.
        assertNotEquals(new String(crypto.encrypt("+21600000001"), StandardCharsets.ISO_8859_1),
                new String(crypto.encrypt("+21600000001"), StandardCharsets.ISO_8859_1));
    }

    @Test
    void consentIdsFollowEachOther() {
        accountService.register(request("+21600000001", true, true, "v0.1"));
        accountService.register(request("+21600000002", false, false, "v0.1"));
        List<String> ids = consentRepository.findAll().stream().map(Consent::getConsentId).sorted().toList();
        assertEquals(List.of("CS-00001", "CS-00002", "CS-00003", "CS-00004"), ids);
    }

    @Test
    void samePhoneCannotRegisterTwice() {
        accountService.register(request("+21600000001", false, false, "v0.1"));
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> accountService.register(request("+21600000001", false, false, "v0.1")));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        assertEquals(1, userRepository.count());
    }

    @Test
    void nothingIsSavedWhenOneInsertFails() {
        // Version refusée par le CHECK de consents : users et identities doivent être annulés aussi.
        assertThrows(RuntimeException.class,
                () -> accountService.register(request("+21600000001", false, false, "mauvaise")));
        assertEquals(0, userRepository.count());
        assertEquals(0, identityRepository.count());
        assertEquals(0, consentRepository.count());
    }

    @Test
    void noAccountWithoutVerifiedCode() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> accountService.register(new RegisterRequestDTO("+21600000001", "faux-jeton", "Amel",
                        true, "60+", "TN-11", "French", "v0.1", true, false, false)));
        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        assertEquals(0, userRepository.count());
    }

    @Test
    void nicknameIsOptional() {
        RegisterResponseDTO response = accountService.register(new RegisterRequestDTO("+21600000001",
                verifiedToken("+21600000001"), "  ", true, "60+", "TN-11", "French", "v0.1", true, false, false));
        assertNull(identityRepository.findAll().get(0).getDisplayNameEnc());
        assertTrue(userRepository.existsById(response.userPid()));
        assertArrayEquals(new Object[] {"Service use"}, response.consentPurposes().toArray());
    }
}
