package tn.chifaa.api.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.ResultActions;

import tn.chifaa.api.entity.User;
import tn.chifaa.api.repository.UserRepository;

/** B5 à B7 : demandes, journal filtré et statistiques. Utilisatrices fictives. */
class DataRequestTest extends StaffTestBase {

    private static final String MINE = "/api/my-data/requests";
    private static final String DATA = "/api/staff/data/";

    @Autowired UserRepository userRepository;
    @Autowired JdbcTemplate jdbc;

    private String amel;
    private String sonia;

    @BeforeEach
    void twoUsers() {
        amel = tokenFactory.forUser(addUser("TN-51"));
        sonia = tokenFactory.forUser(addUser("TN-51"));
    }

    private String addUser(String governorate) {
        User user = new User();
        user.setUserPid("pid-" + UUID.randomUUID());
        user.setAgeBand("40\u201349");
        user.setGovernorate(governorate);
        user.setPreferredLanguage("Darija");
        user.setAgeConfirmed18plus(true);
        user.setRegistrationDate("2026-01-01");
        return userRepository.save(user).getUserPid();
    }

    private ResultActions ask(String token, String type) throws Exception {
        return send(post(MINE), token, "{\"type\":\"" + type + "\"}");
    }

    private String idOf(ResultActions created) throws Exception {
        return created.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()
                .replaceAll(".*\"requestId\":\"([^\"]+)\".*", "$1");
    }

    @Test
    void requestGoesFromTheUserToTheStewardAndBack() throws Exception {
        String id = idOf(ask(amel, "Rectification"));
        ask(amel, "Rectification").andExpect(status().isConflict());

        postAs(STEWARD, DATA + "requests/" + id + "/take", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.handledBy").value(STEWARD));
        send(get(MINE), amel, null).andExpect(jsonPath("$[0].inProgress").value(true));

        String path = DATA + "requests/" + id + "/close";
        postAs(STEWARD, path, "{\"outcome\":\" \",\"inpdpNotified\":false}").andExpect(status().isBadRequest());
        postAs(STEWARD, path, "{\"outcome\":\"ok\",\"inpdpNotified\":true}").andExpect(status().isBadRequest());
        postAs(STEWARD, path, "{\"outcome\":\"TEST - corrig\u00e9\",\"inpdpNotified\":false}")
                .andExpect(status().isOk());
        postAs(STEWARD, path, "{\"outcome\":\"encore\",\"inpdpNotified\":false}").andExpect(status().isConflict());
        postAs(STEWARD, DATA + "requests/" + id + "/take", null).andExpect(status().isConflict());

        send(get(MINE), amel, null).andExpect(jsonPath("$[0].outcome").value("TEST - corrig\u00e9"))
                .andExpect(jsonPath("$[0].closedAt").isNotEmpty())
                // L'utilisatrice ne voit pas qui a traité sa demande.
                .andExpect(content().string(not(containsString(STEWARD))));
        // Une demande traitée n'empêche pas d'en refaire une.
        ask(amel, "Rectification").andExpect(status().isCreated());
    }

    @Test
    void userOnlySeesHerOwnRequests() throws Exception {
        String id = idOf(ask(amel, "Access request"));
        send(get(MINE), sonia, null).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        send(get(DATA + "requests/" + id), amel, null).andExpect(status().isForbidden());
        send(post(DATA + "requests/" + id + "/take"), amel, null).andExpect(status().isForbidden());
        ask(amel, "Autre").andExpect(status().isBadRequest());
    }

    @Test
    void onlyAnIncidentCanBeReportedToTheAuthority() throws Exception {
        String id = idOf(ask(sonia, "Incident / breach"));
        postAs(STEWARD, DATA + "requests/" + id + "/close", "{\"outcome\":\"TEST\",\"inpdpNotified\":true}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.inpdpNotified").value(true));
    }

    @Test
    void deletedAccountDisappearsWithAllItsData() throws Exception {
        String pid = addUser("TN-51");
        String nour = tokenFactory.forUser(pid);
        fillEveryTable(pid);
        idOf(ask(nour, "Access request"));
        String id = idOf(ask(nour, "Deletion request"));
        String path = DATA + "requests/" + id;
        String confirmed = "{\"confirmation\":\"" + id + "\"}";

        // Ni sans prise en charge, ni sans recopier le numéro, ni par un autre rôle.
        postAs(STEWARD, path + "/delete-account", confirmed).andExpect(status().isConflict());
        postAs(STEWARD, path + "/take", null).andExpect(status().isOk());
        postAs(STEWARD, path + "/delete-account", "{\"confirmation\":\"REQ-000\"}")
                .andExpect(status().isBadRequest());
        postAs(SAFETY, path + "/delete-account", confirmed).andExpect(status().isForbidden());
        send(post(path + "/delete-account"), nour, confirmed).andExpect(status().isForbidden());
        assertEquals(1, count("users", pid));

        postAs(STEWARD, path + "/delete-account", confirmed).andExpect(status().isOk())
                .andExpect(jsonPath("$.userPid").isEmpty()).andExpect(jsonPath("$.closedAt").isNotEmpty());

        for (String table : List.of("users", "identities", "health_profiles", "health_checkins", "chat_sessions",
                "game_attempts", "survey_responses", "consents", "safety_events", "data_requests")) {
            assertEquals(0, count(table, pid), table);
        }
        assertEquals(0, jdbc.queryForObject("select count(*) from messages where message_id = ?", Integer.class,
                "MSG-" + pid));
        // La preuve de l'accord et l'événement restent, sans lien avec la personne.
        assertEquals(1, jdbc.queryForObject("select count(*) from consents where consent_id = 'CS-88888'",
                Integer.class));
        assertEquals(1, jdbc.queryForObject("select count(*) from safety_events where event_id = ?", Integer.class,
                "EV-" + pid));

        // Le jeton encore en circulation ne sert plus à rien.
        send(get(MINE), nour, null).andExpect(status().isUnauthorized());
        send(get("/api/v1/auth/me"), nour, null).andExpect(status().isUnauthorized());
        postAs(STEWARD, path + "/delete-account", confirmed).andExpect(status().isConflict());
        getAs(STEWARD, DATA + "access-log?action=Delete&recordRef=" + id)
                .andExpect(jsonPath("$.total").value(1));
        // Les autres comptes n'ont pas bougé.
        send(get(MINE), amel, null).andExpect(status().isOk());
    }

    @Test
    void onlyADeletionRequestDeletesAnAccount() throws Exception {
        String id = idOf(ask(amel, "Rectification"));
        postAs(STEWARD, DATA + "requests/" + id + "/take", null).andExpect(status().isOk());
        postAs(STEWARD, DATA + "requests/" + id + "/delete-account", "{\"confirmation\":\"" + id + "\"}")
                .andExpect(status().isConflict());
        send(get(MINE), amel, null).andExpect(status().isOk());
    }

    private int count(String table, String userPid) {
        return jdbc.queryForObject("select count(*) from " + table + " where user_pid = ?", Integer.class, userPid);
    }

    /** Une ligne fictive dans chaque table liée à une utilisatrice. */
    private void fillEveryTable(String pid) {
        String now = "2026-01-02T10:00:00Z";
        jdbc.update("insert into identities (identity_record_id, user_pid, phone_number_enc, phone_hash)"
                + " values (?, ?, x'00', ?)", "ID-" + pid, pid, "0".repeat(64));
        jdbc.update("insert into health_profiles (user_pid, health_consent_version) values (?, 'v0.1')", pid);
        jdbc.update("insert into health_profile_treatments values (?, 'Surgery')", pid);
        jdbc.update("insert into health_checkins values (?, ?, '2026-01-02')", "CK-" + pid, pid);
        jdbc.update("insert into checkin_side_effects values (?, 'TEST')", "CK-" + pid);
        jdbc.update("insert into chat_sessions (session_id, user_pid, channel, started_at) values (?, ?, 'App', ?)",
                "CH-" + pid, pid, now);
        jdbc.update("insert into messages (message_id, session_id, sender_role, message_timestamp, message_text)"
                + " values (?, ?, 'User', ?, 'TEST')", "MSG-" + pid, "CH-" + pid, now);
        jdbc.update("insert into game_attempts (attempt_id, user_pid, module_id, attempt_number, completion_status)"
                + " values (?, ?, 'GM-01', 1, 'Started')", "GA-" + pid, pid);
        jdbc.update("insert into consents values ('CS-88888', ?, 'Survey', 'v0.1', 'Given', ?, null, 'In-app')",
                pid, now);
        jdbc.update("insert into survey_responses (response_id, user_pid, consent_id, survey_wave, survey_date)"
                + " values (?, ?, 'CS-88888', 'W1', '2026-01-02')", "SR-" + pid, pid);
        jdbc.update("insert into safety_events (event_id, user_pid, session_id, trigger_type, severity, flagged_at)"
                + " values (?, ?, ?, 'TEST', 'Low', ?)", "EV-" + pid, pid, "CH-" + pid, now);
    }

    @Test
    void accessLogIsFilteredByTheServer() throws Exception {
        String id = idOf(ask(amel, "Deletion request"));
        getAs(STEWARD, DATA + "requests/" + id).andExpect(status().isOk());
        postAs(STEWARD, DATA + "requests/" + id + "/take", null).andExpect(status().isOk());
        getAs(SAFETY, "/api/staff/safety/events").andExpect(status().isOk());

        String log = DATA + "access-log";
        getAs(STEWARD, log + "?recordRef=" + id).andExpect(jsonPath("$.total").value(2));
        getAs(STEWARD, log + "?recordRef=" + id + "&action=Edit").andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.lines[0].staffId").value(STEWARD));
        getAs(STEWARD, log + "?staffId=" + SAFETY).andExpect(status().isOk())
                .andExpect(jsonPath("$.lines[?(@.staffId != 'SR-01')]").isEmpty())
                .andExpect(jsonPath("$.staffIds[?(@ == 'DS-01')]").exists());
        getAs(STEWARD, log + "?from=2999-01-01T00:00:00Z").andExpect(jsonPath("$.total").value(0));
        getAs(STEWARD, log + "?from=hier").andExpect(status().isBadRequest());
    }

    @Test
    void accessLogComesInPagesWithoutRepetition() throws Exception {
        String id = idOf(ask(sonia, "Access request"));
        for (int i = 0; i < 60; i++) {
            getAs(STEWARD, DATA + "requests/" + id).andExpect(status().isOk());
        }
        String log = DATA + "access-log?recordRef=" + id + "&page=";
        getAs(STEWARD, log + 0).andExpect(jsonPath("$.total").value(60))
                .andExpect(jsonPath("$.lines.length()").value(50));
        getAs(STEWARD, log + 1).andExpect(jsonPath("$.lines.length()").value(10));
        getAs(STEWARD, log + 2).andExpect(jsonPath("$.lines.length()").value(0));
    }

    @Test
    void statisticsNeverShowASmallGroup() throws Exception {
        for (int i = 0; i < 6; i++) {
            addUser("TN-52");
        }
        addUser("TN-83");
        ask(amel, "Access request");
        getAs(STEWARD, DATA + "statistics").andExpect(status().isOk())
                .andExpect(jsonPath("$.users").isNumber())
                .andExpect(jsonPath("$.governorates['TN-83']").doesNotExist())
                .andExpect(jsonPath("$.governorates[?(@ < 5)]").isEmpty())
                .andExpect(jsonPath("$.ageBands[?(@ < 5)]").isEmpty())
                .andExpect(jsonPath("$.languages[?(@ < 5)]").isEmpty())
                .andExpect(jsonPath("$.requests[?(@ < 5)]").isEmpty())
                .andExpect(content().string(not(containsString("pid-"))));
        getAs(STEWARD, DATA + "access-log?action=Read")
                .andExpect(jsonPath("$.lines[?(@.purpose == 'Analysis')]").exists());
    }
}
