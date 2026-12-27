package tn.chifaa.api.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import tn.chifaa.api.entity.Staff;
import tn.chifaa.api.entity.User;
import tn.chifaa.api.repository.UserRepository;

/** B1 : connexion du personnel, et chaque rôle enfermé dans son espace. */
class StaffAccessTest extends StaffTestBase {

    /** Une adresse par fonctionnalité, rangée par rôle autorisé. */
    private static final Map<String, List<String>> SPACES = Map.of(
            STEWARD, List.of("/api/staff/data/consents", "/api/staff/data/requests",
                    "/api/staff/data/access-log", "/api/staff/data/identities",
                    "/api/staff/data/statistics"),
            CLINICIAN, List.of("/api/staff/review/sheets"),
            SAFETY, List.of("/api/staff/safety/events", "/api/staff/safety/reviewers"),
            CONTENT, List.of("/api/staff/content/sheets", "/api/staff/content/services",
                    "/api/staff/content/modules"),
            ADMIN, List.of("/api/staff/admin/accounts"));

    private static final List<String> USER_PAGES = List.of("/api/library/sheets", "/api/directory/services",
            "/api/chat/sessions", "/api/health/journey", "/api/v1/auth/me", "/api/game/modules",
            "/api/my-data/requests");

    @Autowired UserRepository userRepository;

    private ResultActions login(String login, String password) throws Exception {
        return mvc.perform(post("/api/staff/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"" + login + "\",\"password\":\"" + password + "\"}"));
    }

    @Test
    void eachAccountGetsItsOwnRole() throws Exception {
        login("donnees@chifaa.test", PASSWORD).andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("Data steward"));
        login("clinique@chifaa.test", PASSWORD).andExpect(jsonPath("$.role").value("Clinical reviewer"));
        login("contenu@chifaa.test", PASSWORD).andExpect(jsonPath("$.role").value("Content team"));
        // Majuscules et espaces autour de l'identifiant ne comptent pas.
        String body = login(" Securite@chifaa.test ", PASSWORD)
                .andExpect(jsonPath("$.role").value("Safety reviewer"))
                .andReturn().getResponse().getContentAsString();
        String token = body.replaceAll(".*\"accessToken\":\"([^\"]+)\".*", "$1");
        send(get("/api/staff/safety/events"), token, null).andExpect(status().isOk());
    }

    @Test
    void wrongPasswordAndUnknownLoginGiveTheSameAnswerThenBlock() throws Exception {
        for (String login : List.of("securite2@chifaa.test", "inconnu@chifaa.test")) {
            for (int i = 0; i < 5; i++) {
                login(login, "mauvais").andExpect(status().isUnauthorized());
            }
            login(login, PASSWORD).andExpect(status().isTooManyRequests());
        }
    }

    @Test
    void passwordsAreHashed() {
        for (Staff staff : staffRepository.findAll()) {
            assertTrue(staff.getPasswordHash().startsWith("$2"));
            assertFalse(staff.getPasswordHash().contains(PASSWORD));
        }
    }

    @Test
    void eachRoleOnlyOpensItsOwnSpace() throws Exception {
        for (String staffId : SPACES.keySet()) {
            for (var space : SPACES.entrySet()) {
                for (String path : space.getValue()) {
                    getAs(staffId, path).andExpect(space.getKey().equals(staffId)
                            ? status().isOk() : status().isForbidden());
                }
            }
            for (String path : USER_PAGES) {
                getAs(staffId, path).andExpect(status().isForbidden());
            }
        }
    }

    @Test
    void contentTeamCannotApproveAndReviewerCannotWrite() throws Exception {
        String approval = "{\"contentVersion\":\"v1.0\",\"reviewDate\":\"2026-01-01\",\"expiryDate\":\"2099-01-01\"}";
        postAs(CONTENT, "/api/staff/review/sheets/KB-0013/approve", approval).andExpect(status().isForbidden());
        postAs(CONTENT, "/api/staff/review/sheets/KB-0013/retire", null).andExpect(status().isForbidden());
        postAs(CLINICIAN, "/api/staff/content/sheets", "{}").andExpect(status().isForbidden());
    }

    @Test
    void userNeverOpensTheBackOffice() throws Exception {
        addUser("pid-fictif");
        String user = tokenFactory.forUser("pid-fictif");
        for (List<String> paths : SPACES.values()) {
            for (String path : paths) {
                send(get(path), user, null).andExpect(status().isForbidden());
                mvc.perform(get(path)).andExpect(status().isUnauthorized());
            }
        }
    }

    @Test
    void userOnlySeesAndChangesHerOwnAccount() throws Exception {
        addUser("pid-amel");
        addUser("pid-sonia");
        String amel = tokenFactory.forUser("pid-amel");
        String profile = "{\"ageBand\":\"50\u201359\",\"governorate\":\"TN-11\",\"preferredLanguage\":\"French\","
                + "\"ageConfirmed18plus\":true}";
        send(get("/api/users/pid-amel"), amel, null).andExpect(status().isOk());
        send(put("/api/users/pid-amel"), amel, profile).andExpect(status().isOk());

        send(get("/api/users/pid-sonia"), amel, null).andExpect(status().isForbidden());
        send(put("/api/users/pid-sonia"), amel, profile).andExpect(status().isForbidden());
        send(get("/api/users"), amel, null).andExpect(status().isForbidden());
        send(delete("/api/users/pid-sonia"), amel, null).andExpect(status().isForbidden());
        mvc.perform(get("/api/users")).andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/users/pid-sonia")).andExpect(status().isUnauthorized());
        getAs(STEWARD, "/api/users/pid-amel").andExpect(status().isForbidden());
    }

    @Test
    void disabledAccountLosesAccessImmediately() throws Exception {
        Staff staff = staffRepository.findById("SR-02").orElseThrow();
        getAs("SR-02", "/api/staff/safety/events").andExpect(status().isOk());
        staff.setActive(false);
        staffRepository.save(staff);
        try {
            getAs("SR-02", "/api/staff/safety/events").andExpect(status().isForbidden());
        } finally {
            staff.setActive(true);
            staffRepository.save(staff);
        }
    }

    /** Chaque lecture écrit dans le journal : SQLite doit faire attendre, pas refuser. */
    @Test
    void simultaneousRequestsAllSucceed() throws Exception {
        ExecutorService threads = Executors.newFixedThreadPool(8);
        try {
            List<Callable<Integer>> requests = IntStream.range(0, 40).<Callable<Integer>>mapToObj(i -> () ->
                    getAs(i % 2 == 0 ? STEWARD : SAFETY,
                            i % 2 == 0 ? "/api/staff/data/consents" : "/api/staff/safety/events")
                            .andReturn().getResponse().getStatus()).toList();
            for (Future<Integer> answer : threads.invokeAll(requests)) {
                assertEquals(200, answer.get());
            }
        } finally {
            threads.shutdown();
        }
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
}
