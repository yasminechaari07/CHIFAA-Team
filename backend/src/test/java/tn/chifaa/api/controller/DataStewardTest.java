package tn.chifaa.api.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;

import tn.chifaa.api.repository.ConsentRepository;
import tn.chifaa.api.repository.IdentityRepository;
import tn.chifaa.api.repository.UserRepository;
import tn.chifaa.api.service.AccountService;
import tn.chifaa.api.service.OtpService;
import tn.chifaa.api.service.dto.RegisterRequestDTO;
import tn.chifaa.api.service.dto.RegisterResponseDTO;

/** Espace du responsable des données. Numéros fictifs. */
class DataStewardTest extends StaffTestBase {

    private static final String DATA = "/api/staff/data/";
    private static final String AMEL = "+21600000001";
    private static final String SONIA = "+21600000002";

    @Autowired AccountService accountService;
    @Autowired OtpService otpService;
    @Autowired UserRepository userRepository;
    @Autowired IdentityRepository identityRepository;
    @Autowired ConsentRepository consentRepository;

    private RegisterResponseDTO amel;

    @BeforeEach
    void twoAccounts() {
        when(smsService.send(anyString())).thenReturn(true);
        consentRepository.deleteAll();
        identityRepository.deleteAll();
        userRepository.deleteAll();
        amel = register(AMEL, "Amel");
        register(SONIA, "");
    }

    private RegisterResponseDTO register(String phone, String nickname) {
        otpService.sendCode(phone);
        ArgumentCaptor<String> sms = ArgumentCaptor.forClass(String.class);
        verify(smsService, atLeastOnce()).send(sms.capture());
        String code = sms.getValue().replaceAll(".*est ([0-9]{6}).*", "$1");
        return accountService.register(new RegisterRequestDTO(phone, otpService.verifyCode(phone, code), nickname,
                true, "40\u201349", "TN-51", "Darija", "v0.1", true, true, false));
    }

    private String identityOf(String userPid) {
        return identityRepository.findAll().stream()
                .filter(identity -> identity.getUser().getUserPid().equals(userPid))
                .findFirst().orElseThrow().getIdentityRecordId();
    }

    @Test
    void identityListIsPseudonymousAndEachReadingIsLogged() throws Exception {
        String id = identityOf(amel.userPid());
        getAs(STEWARD, DATA + "identities").andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(content().string(not(containsString("2160000"))))
                .andExpect(content().string(not(containsString("Amel"))));
        getAs(STEWARD, DATA + "identities/" + id).andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").value(AMEL)).andExpect(jsonPath("$.nickname").value("Amel"));
        getAs(STEWARD, DATA + "access-log").andExpect(status().isOk())
                .andExpect(jsonPath("$.lines[?(@.recordRef == '" + id + "' && @.action == 'Read' "
                        + "&& @.staffId == 'DS-01' && @.tableName == 'identities')]").exists());
    }

    @Test
    void correctedNumberCanLogInButNeverTakesAnotherAccount() throws Exception {
        String path = DATA + "identities/" + identityOf(amel.userPid());
        putAs(STEWARD, path, "{\"phone\":\"" + SONIA + "\",\"nickname\":\"\"}").andExpect(status().isConflict());
        putAs(STEWARD, path, "{\"phone\":\"abc\",\"nickname\":\"\"}").andExpect(status().isBadRequest());
        putAs(STEWARD, path, "{\"phone\":\"+21600000003\",\"nickname\":\"Amel B\"}").andExpect(status().isOk());
        getAs(STEWARD, path).andExpect(jsonPath("$.phone").value("+21600000003"))
                .andExpect(jsonPath("$.nickname").value("Amel B"));
        accountService.sendLoginCode("+21600000003");
    }

    @Test
    void withdrawingHealthConsentClosesTheHealthSpace() throws Exception {
        String health = consentRepository.findByUserUserPid(amel.userPid()).stream()
                .filter(consent -> consent.getConsentPurpose().equals("Health data"))
                .findFirst().orElseThrow().getConsentId();
        send(get("/api/health/access"), amel.accessToken(), null).andExpect(status().isNoContent());
        postAs(STEWARD, DATA + "consents/" + health + "/withdraw", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Withdrawn"));
        send(get("/api/health/access"), amel.accessToken(), null).andExpect(status().isForbidden());
        postAs(STEWARD, DATA + "consents/" + health + "/withdraw", null).andExpect(status().isConflict());
    }

    @Test
    void openRequestsComeFirst() throws Exception {
        String json = getAs(STEWARD, DATA + "requests").andExpect(status().isOk())
                .andExpect(jsonPath("$[0].requestId").value("REQ-901"))
                .andReturn().getResponse().getContentAsString();
        // Plus aucune demande ouverte après la première demande traitée.
        assertTrue(json.lastIndexOf("\"closedAt\":null") < json.indexOf("\"closedAt\":\""));
    }
}
