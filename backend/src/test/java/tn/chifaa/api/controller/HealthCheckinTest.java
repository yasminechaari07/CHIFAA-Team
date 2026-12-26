package tn.chifaa.api.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.ResultActions;

/** Bilan : date et effets secondaires. Réponses fictives. */
class HealthCheckinTest extends HealthTestBase {

    private static final String CHECKIN = """
            {"checkinDate":"2026-01-15","sideEffects":["TMP-FATIGUE","TMP-PAIN"]}""";

    /** Lit directement les tables, pour vérifier ce qui est vraiment enregistré. */
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void amelGivesHealthConsent() {
        addConsent("CS-00003", AMEL, "Health data", "Given", "2026-01-01T10:00:00Z");
    }

    private ResultActions send(String userPid, String json) throws Exception {
        return mvc.perform(post("/api/health/checkins").with(jwt().jwt(token -> token.subject(userPid)))
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private int count(String table) {
        return jdbc.queryForObject("select count(*) from " + table, Integer.class);
    }

    @Test
    void checkinIsSavedWithItsDateAndEffects() throws Exception {
        send(AMEL, CHECKIN).andExpect(status().isCreated())
                .andExpect(jsonPath("$.checkinId").isNotEmpty())
                .andExpect(jsonPath("$.checkinDate").value("2026-01-15"));
        assertEquals(1, count("health_checkins"));
        assertEquals(AMEL, jdbc.queryForObject("select user_pid from health_checkins", String.class));
        assertEquals("2026-01-15", jdbc.queryForObject("select checkin_date from health_checkins", String.class));
        assertEquals(List.of("TMP-FATIGUE", "TMP-PAIN"), jdbc.queryForList(
                "select side_effect from checkin_side_effects order by side_effect", String.class));
    }

    @Test
    void noEffectIsAValidCheckin() throws Exception {
        send(AMEL, "{\"checkinDate\":\"2026-01-15\",\"sideEffects\":[]}").andExpect(status().isCreated());
        assertEquals(1, count("health_checkins"));
        assertEquals(0, count("checkin_side_effects"));
    }

    @Test
    void futureMissingOrInvalidAnswersAreRefused() throws Exception {
        send(AMEL, "{\"checkinDate\":\"" + LocalDate.now().plusDays(2) + "\",\"sideEffects\":[]}")
                .andExpect(status().isBadRequest());
        send(AMEL, "{\"sideEffects\":[]}").andExpect(status().isBadRequest());
        send(AMEL, "{\"checkinDate\":\"2026-02-31\",\"sideEffects\":[]}").andExpect(status().isBadRequest());
        send(AMEL, "{\"checkinDate\":\"2026-01-15\"}").andExpect(status().isBadRequest());
        send(AMEL, "{\"checkinDate\":\"2026-01-15\",\"sideEffects\":[\"\"]}").andExpect(status().isBadRequest());
        assertEquals(0, count("health_checkins"));
    }

    @Test
    void nothingIsWrittenWithoutConsentOrToken() throws Exception {
        send(SONIA, CHECKIN).andExpect(status().isForbidden());
        mvc.perform(post("/api/health/checkins").contentType(MediaType.APPLICATION_JSON).content(CHECKIN))
                .andExpect(status().isUnauthorized());
        assertEquals(0, count("health_checkins"));
    }

    private ResultActions history(String userPid) throws Exception {
        return mvc.perform(get("/api/health/checkins").with(jwt().jwt(token -> token.subject(userPid))));
    }

    @Test
    void historyGoesFromOldestToNewestThenByOrderOfEntry() throws Exception {
        history(AMEL).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        send(AMEL, "{\"checkinDate\":\"2026-02-10\",\"sideEffects\":[\"TMP-FATIGUE\",\"TMP-PAIN\"]}");
        send(AMEL, "{\"checkinDate\":\"2026-02-10\",\"sideEffects\":[\"TMP-NAUSEA\"]}");
        send(AMEL, "{\"checkinDate\":\"2026-01-20\",\"sideEffects\":[]}");
        history(AMEL).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].checkinDate").value("2026-01-20"))
                .andExpect(jsonPath("$[0].sideEffects.length()").value(0))
                .andExpect(jsonPath("$[1].sideEffects.length()").value(2))
                .andExpect(jsonPath("$[2].sideEffects[0]").value("TMP-NAUSEA"));
    }

    @Test
    void historyIsPersonalAndNeedsConsentAndToken() throws Exception {
        send(AMEL, CHECKIN).andExpect(status().isCreated());
        history(SONIA).andExpect(status().isForbidden());
        addConsent("CS-00004", SONIA, "Health data", "Given", "2026-01-01T10:00:00Z");
        history(SONIA).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        addConsent("CS-00005", AMEL, "Health data", "Withdrawn", "2026-02-01T10:00:00Z");
        history(AMEL).andExpect(status().isForbidden());
        mvc.perform(get("/api/health/checkins")).andExpect(status().isUnauthorized());
    }
}
