package tn.chifaa.api.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Year;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import tn.chifaa.api.entity.Consent;
import tn.chifaa.api.entity.HealthProfile;
import tn.chifaa.api.repository.HealthProfileRepository;

/** « Mon parcours » : enregistrer et relire. Réponses fictives. */
class HealthJourneyTest extends HealthTestBase {

    private static final String JOURNEY = """
            {"cancerType":"Breast","carePhase":"TMP-IN_TREATMENT","diagnosisPeriodBand":"1\u20132 yrs",
             "diagnosisYear":2024,"treatments":["Surgery","Chemotherapy"],"facilityType":"Abroad"}""";
    private static final String EMPTY = """
            {"cancerType":null,"carePhase":null,"diagnosisPeriodBand":null,
             "diagnosisYear":null,"treatments":[],"facilityType":null}""";

    @Autowired HealthProfileRepository healthProfileRepository;

    @BeforeEach
    void amelGivesHealthConsent() {
        addConsent("CS-00003", AMEL, "Health data", "Given", "2026-01-01T10:00:00Z");
    }

    private ResultActions read(String userPid) throws Exception {
        return mvc.perform(get("/api/health/journey").with(jwt().jwt(token -> token.subject(userPid))));
    }

    private ResultActions save(String userPid, String json) throws Exception {
        return mvc.perform(put("/api/health/journey").with(jwt().jwt(token -> token.subject(userPid)))
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void savedJourneyIsReadAgain() throws Exception {
        read(AMEL).andExpect(status().isOk()).andExpect(content().json(EMPTY));
        save(AMEL, JOURNEY).andExpect(status().isOk());
        read(AMEL).andExpect(status().isOk()).andExpect(content().json(JOURNEY));
        assertEquals("v0.1", healthProfileRepository.findById(AMEL).orElseThrow().getHealthConsentVersion());
    }

    @Test
    void newAnswersReplaceTheOldOnesButKeepTheFertilityChoice() throws Exception {
        save(AMEL, JOURNEY).andExpect(status().isOk());
        HealthProfile profile = healthProfileRepository.findById(AMEL).orElseThrow();
        profile.setFertilityInfoInterest(true);
        // Collection chargée à la demande : on redonne les mêmes traitements.
        profile.setTreatments(new java.util.HashSet<>(java.util.Set.of("Surgery", "Chemotherapy")));
        healthProfileRepository.save(profile);

        save(AMEL, "{\"treatments\":[\"Surgery\",\"Radiotherapy\"]}").andExpect(status().isOk());
        read(AMEL).andExpect(jsonPath("$.cancerType").isEmpty())
                .andExpect(jsonPath("$.diagnosisYear").isEmpty())
                .andExpect(content().json("{\"treatments\":[\"Radiotherapy\",\"Surgery\"]}"))
                .andExpect(jsonPath("$.treatments.length()").value(2));
        assertEquals(true, healthProfileRepository.findById(AMEL).orElseThrow().getFertilityInfoInterest());
    }

    @Test
    void nothingIsReadOrWrittenWithoutConsent() throws Exception {
        save(SONIA, JOURNEY).andExpect(status().isForbidden());
        read(SONIA).andExpect(status().isForbidden());
        assertEquals(0, healthProfileRepository.count());
    }

    @Test
    void withdrawnConsentClosesTheSavedJourney() throws Exception {
        save(AMEL, JOURNEY).andExpect(status().isOk());
        Consent consent = consentRepository.findById("CS-00003").orElseThrow();
        consent.setConsentStatus("Withdrawn");
        consent.setWithdrawnAt("2026-02-01T10:00:00Z");
        consentRepository.save(consent);
        read(AMEL).andExpect(status().isForbidden());
        save(AMEL, EMPTY).andExpect(status().isForbidden());
        assertEquals("Breast", healthProfileRepository.findById(AMEL).orElseThrow().getCancerType());
    }

    @Test
    void everyoneSeesOnlyHerOwnJourney() throws Exception {
        addConsent("CS-00004", SONIA, "Health data", "Given", "2026-01-01T10:00:00Z");
        save(AMEL, JOURNEY).andExpect(status().isOk());
        read(SONIA).andExpect(status().isOk()).andExpect(content().json(EMPTY));
    }

    @Test
    void valuesOutsideTheListsAreRefused() throws Exception {
        save(AMEL, "{\"cancerType\":\"Autre valeur\"}").andExpect(status().isBadRequest());
        save(AMEL, "{\"treatments\":[\"Autre valeur\"]}").andExpect(status().isBadRequest());
        save(AMEL, "{\"diagnosisYear\":1949}").andExpect(status().isBadRequest());
        save(AMEL, "{\"diagnosisYear\":" + (Year.now().getValue() + 1) + "}").andExpect(status().isBadRequest());
        assertEquals(0, healthProfileRepository.count());
    }

    @Test
    void noTokenMeansUnauthorized() throws Exception {
        mvc.perform(get("/api/health/journey")).andExpect(status().isUnauthorized());
    }
}
