package tn.chifaa.api.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import tn.chifaa.api.entity.User;
import tn.chifaa.api.repository.StaffRepository;
import tn.chifaa.api.repository.UserRepository;
import tn.chifaa.api.security.TokenFactory;
import tn.chifaa.api.service.SmsService;

/**
 * Base des tests du back-office : comptes de démonstration, base temporaire et vrais jetons,
 * pour que les droits soient vérifiés comme en vrai.
 */
@SpringBootTest
@AutoConfigureMockMvc
abstract class StaffTestBase {

    static final String PASSWORD = "mot-de-passe-de-test";
    static final String ADMIN = "AD-01";
    static final String STEWARD = "DS-01";
    static final String CLINICIAN = "CR-01";
    static final String SAFETY = "SR-01";
    static final String CONTENT = "CT-01";

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) throws Exception {
        Path db = Files.createTempFile("chifaa-staff-test", ".db");
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + db + "?foreign_keys=on");
        registry.add("chifaa.crypto.aes-key", () -> "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=");
        registry.add("chifaa.crypto.hmac-key", () -> "ZmVkY2JhOTg3NjU0MzIxMGZlZGNiYTk4NzY1NDMyMTA=");
        registry.add("chifaa.jwt.key", () -> "YWJjZGVmMDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODk=");
        registry.add("chifaa.staff.demo-password", () -> PASSWORD);
    }

    @Autowired MockMvc mvc;
    @Autowired TokenFactory tokenFactory;
    @Autowired StaffRepository staffRepository;
    @Autowired UserRepository users;
    @MockitoBean SmsService smsService;

    /** Jeton d'une utilisatrice fictive : son compte doit exister, sinon il est refusé. */
    String userToken() {
        User user = new User();
        user.setUserPid("pid-" + UUID.randomUUID());
        user.setAgeBand("40\u201349");
        user.setGovernorate("TN-51");
        user.setPreferredLanguage("Darija");
        user.setAgeConfirmed18plus(true);
        user.setRegistrationDate("2026-01-01");
        return tokenFactory.forUser(users.save(user).getUserPid());
    }

    ResultActions getAs(String staffId, String path) throws Exception {
        return send(get(path), tokenFactory.forStaff(staffId), null);
    }

    ResultActions postAs(String staffId, String path, String json) throws Exception {
        return send(post(path), tokenFactory.forStaff(staffId), json);
    }

    ResultActions putAs(String staffId, String path, String json) throws Exception {
        return send(put(path), tokenFactory.forStaff(staffId), json);
    }

    ResultActions send(MockHttpServletRequestBuilder request, String token, String json) throws Exception {
        if (json != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mvc.perform(request.header("Authorization", "Bearer " + token));
    }
}
