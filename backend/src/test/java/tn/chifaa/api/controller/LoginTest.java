package tn.chifaa.api.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import tn.chifaa.api.entity.Consent;
import tn.chifaa.api.repository.ConsentRepository;
import tn.chifaa.api.repository.IdentityRepository;
import tn.chifaa.api.repository.UserRepository;
import tn.chifaa.api.service.AccountService;
import tn.chifaa.api.service.OtpService;
import tn.chifaa.api.service.SmsService;
import tn.chifaa.api.service.dto.RegisterRequestDTO;
import tn.chifaa.api.service.dto.RegisterResponseDTO;

/** Connexion par jeton, à travers les vraies routes HTTP. Numéros fictifs, base temporaire. */
@SpringBootTest
@AutoConfigureMockMvc
class LoginTest {

    private static final String AMEL = "+21600000001";
    private static final String SONIA = "+21600000002";

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) throws Exception {
        Path db = Files.createTempFile("chifaa-login-test", ".db");
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + db + "?foreign_keys=on");
        registry.add("chifaa.crypto.aes-key", () -> "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=");
        registry.add("chifaa.crypto.hmac-key", () -> "ZmVkY2JhOTg3NjU0MzIxMGZlZGNiYTk4NzY1NDMyMTA=");
        registry.add("chifaa.jwt.key", () -> "YWJjZGVmMDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODk=");
    }

    @Autowired MockMvc mvc;
    @Autowired AccountService accountService;
    @Autowired OtpService otpService;
    @Autowired UserRepository userRepository;
    @Autowired IdentityRepository identityRepository;
    @Autowired ConsentRepository consentRepository;
    @Autowired JwtDecoder jwtDecoder;
    @Autowired JwtEncoder jwtEncoder;
    @MockitoBean SmsService smsService;

    @BeforeEach
    void emptyTables() {
        when(smsService.send(anyString())).thenReturn(true);
        consentRepository.deleteAll();
        identityRepository.deleteAll();
        userRepository.deleteAll();
    }

    private String newCode(String phone) {
        otpService.sendCode(phone);
        ArgumentCaptor<String> sms = ArgumentCaptor.forClass(String.class);
        verify(smsService, atLeastOnce()).send(sms.capture());
        return sms.getValue().replaceAll(".*est ([0-9]{6}).*", "$1");
    }

    private RegisterResponseDTO register(String phone, boolean health) {
        return accountService.register(new RegisterRequestDTO(phone,
                otpService.verifyCode(phone, newCode(phone)), "", true, "40\u201349", "TN-51",
                "Darija", "v0.1", true, health, false));
    }

    private ResultActions login(String phone, String code) throws Exception {
        return mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"phone\":\"" + phone + "\",\"code\":\"" + code + "\"}"));
    }

    private ResultActions me(String token) throws Exception {
        return mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + token));
    }

    @Test
    void loginGivesATokenForTheRightAccount() throws Exception {
        String amel = register(AMEL, true).userPid();
        register(SONIA, false);

        String body = login(AMEL, newCode(AMEL)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = body.replaceAll(".*\"accessToken\":\"([^\"]+)\".*", "$1");
        assertEquals(amel, jwtDecoder.decode(token).getSubject());
        me(token).andExpect(status().isOk())
                .andExpect(jsonPath("$.user.userPid").value(amel))
                .andExpect(jsonPath("$.user.governorate").value("TN-51"))
                .andExpect(jsonPath("$.consentPurposes[0]").value("Service use"))
                .andExpect(jsonPath("$.consentPurposes[1]").value("Health data"));
    }

    private ResultActions requestLoginCode(String phone) throws Exception {
        return mvc.perform(post("/api/v1/auth/login/otp").contentType(MediaType.APPLICATION_JSON)
                .content("{\"phone\":\"" + phone + "\"}"));
    }

    @Test
    void registeredNumberReceivesACodeThatOpensTheAccount() throws Exception {
        register(AMEL, true);
        clearInvocations(smsService);
        requestLoginCode(AMEL).andExpect(status().isOk()).andExpect(jsonPath("$.expiresIn").value(300));
        ArgumentCaptor<String> sms = ArgumentCaptor.forClass(String.class);
        verify(smsService).send(sms.capture());
        login(AMEL, sms.getValue().replaceAll(".*est ([0-9]{6}).*", "$1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    void unknownNumberIsToldToRegisterWithoutAnySms() throws Exception {
        register(AMEL, true);
        clearInvocations(smsService);
        requestLoginCode(SONIA).andExpect(status().isNotFound());
        verify(smsService, never()).send(anyString());
    }

    @Test
    void registrationTokenOnlyShowsAcceptedConsents() throws Exception {
        RegisterResponseDTO sonia = register(SONIA, false);
        me(sonia.accessToken()).andExpect(status().isOk())
                .andExpect(jsonPath("$.user.userPid").value(sonia.userPid()))
                .andExpect(jsonPath("$.consentPurposes.length()").value(1));
    }

    @Test
    void withdrawnConsentIsNotListed() throws Exception {
        RegisterResponseDTO amel = register(AMEL, true);
        for (Consent consent : consentRepository.findByUserUserPid(amel.userPid())) {
            if (consent.getConsentPurpose().equals("Health data")) {
                consent.setConsentStatus("Withdrawn");
                consent.setWithdrawnAt(consent.getGivenAt());
                consentRepository.save(consent);
            }
        }
        me(amel.accessToken()).andExpect(status().isOk())
                .andExpect(jsonPath("$.consentPurposes.length()").value(1))
                .andExpect(jsonPath("$.consentPurposes[0]").value("Service use"));
    }

    @Test
    void wrongCodeOrUnknownNumberIsRefused() throws Exception {
        register(AMEL, true);
        String code = newCode(AMEL);
        login(AMEL, code.equals("000000") ? "111111" : "000000").andExpect(status().isBadRequest());
        login(SONIA, newCode(SONIA)).andExpect(status().isNotFound());
    }

    @Test
    void missingModifiedOrExpiredTokenIsRefused() throws Exception {
        RegisterResponseDTO amel = register(AMEL, true);
        mvc.perform(get("/api/v1/auth/me")).andExpect(status().isUnauthorized());

        String[] parts = amel.accessToken().split("\\.");
        String signature = (parts[2].startsWith("A") ? "B" : "A") + parts[2].substring(1);
        me(parts[0] + "." + parts[1] + "." + signature).andExpect(status().isUnauthorized());

        Instant past = Instant.now().minusSeconds(7200);
        String expired = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                JwtClaimsSet.builder().subject(amel.userPid()).issuedAt(past)
                        .expiresAt(past.plusSeconds(3600)).build())).getTokenValue();
        me(expired).andExpect(status().isUnauthorized());
    }
}
