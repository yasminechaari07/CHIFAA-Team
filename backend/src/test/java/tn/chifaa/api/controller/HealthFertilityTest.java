package tn.chifaa.api.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import tn.chifaa.api.repository.HealthProfileRepository;

/** Choix fertilité : oui, non ou sans réponse. Réponses fictives. */
class HealthFertilityTest extends HealthTestBase {

    @Autowired HealthProfileRepository healthProfileRepository;

    @BeforeEach
    void amelGivesHealthConsent() {
        addConsent("CS-00003", AMEL, "Health data", "Given", "2026-01-01T10:00:00Z");
    }

    private ResultActions read(String userPid) throws Exception {
        return mvc.perform(get("/api/health/fertility").with(jwt().jwt(token -> token.subject(userPid))));
    }

    private ResultActions save(String path, String userPid, String json) throws Exception {
        return mvc.perform(put("/api/health/" + path).with(jwt().jwt(token -> token.subject(userPid)))
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void choiceIsSavedChangedAndCleared() throws Exception {
        read(AMEL).andExpect(status().isOk()).andExpect(jsonPath("$.interested").isEmpty());
        save("fertility", AMEL, "{\"interested\":true}").andExpect(status().isOk());
        read(AMEL).andExpect(jsonPath("$.interested").value(true));
        save("fertility", AMEL, "{\"interested\":false}").andExpect(status().isOk());
        read(AMEL).andExpect(jsonPath("$.interested").value(false));
        save("fertility", AMEL, "{\"interested\":null}").andExpect(status().isOk());
        read(AMEL).andExpect(jsonPath("$.interested").isEmpty());
    }

    @Test
    void choiceDoesNotChangeTheJourney() throws Exception {
        save("journey", AMEL, "{\"cancerType\":\"Breast\",\"treatments\":[\"Surgery\"]}").andExpect(status().isOk());
        save("fertility", AMEL, "{\"interested\":true}").andExpect(status().isOk());
        mvc.perform(get("/api/health/journey").with(jwt().jwt(token -> token.subject(AMEL))))
                .andExpect(jsonPath("$.cancerType").value("Breast"))
                .andExpect(jsonPath("$.treatments[0]").value("Surgery"));
    }

    @Test
    void choiceIsPersonalAndNeedsConsentAndToken() throws Exception {
        save("fertility", SONIA, "{\"interested\":true}").andExpect(status().isForbidden());
        read(SONIA).andExpect(status().isForbidden());
        assertEquals(0, healthProfileRepository.count());

        save("fertility", AMEL, "{\"interested\":true}").andExpect(status().isOk());
        addConsent("CS-00004", SONIA, "Health data", "Given", "2026-01-01T10:00:00Z");
        read(SONIA).andExpect(status().isOk()).andExpect(jsonPath("$.interested").isEmpty());
        mvc.perform(get("/api/health/fertility")).andExpect(status().isUnauthorized());
    }
}
