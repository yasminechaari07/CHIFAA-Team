package tn.chifaa.api.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import tn.chifaa.api.entity.SafetyEvent;
import tn.chifaa.api.repository.AccessLogRepository;
import tn.chifaa.api.repository.SafetyEventRepository;

/** B3 : tri par gravité, attribution, statut, action et délai de résolution. */
class SafetyQueueTest extends StaffTestBase {

    private static final String EVENTS = "/api/staff/safety/events";

    @Autowired SafetyEventRepository safetyEventRepository;
    @Autowired AccessLogRepository accessLogRepository;

    @BeforeEach
    void threeEvents() {
        safetyEventRepository.deleteAll();
        addEvent("bas", "Low", 300);
        addEvent("critique", "Critical", 90);
        addEvent("moyen", "Medium", 200);
    }

    private void addEvent(String id, String severity, int minutesAgo) {
        SafetyEvent event = new SafetyEvent();
        event.setEventId(id);
        event.setTriggerType("TEST");
        event.setSeverity(severity);
        event.setFlaggedAt(Instant.now().minus(minutesAgo, ChronoUnit.MINUTES)
                .truncatedTo(ChronoUnit.SECONDS).toString());
        safetyEventRepository.save(event);
    }

    private static String update(String reviewer, String status, String action) {
        return "{\"reviewerId\":" + quoted(reviewer) + ",\"status\":\"" + status
                + "\",\"actionTaken\":" + quoted(action) + "}";
    }

    private static String quoted(String value) {
        return value == null ? "null" : "\"" + value + "\"";
    }

    @Test
    void mostSevereEventsComeFirst() throws Exception {
        getAs(SAFETY, EVENTS).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].eventId", contains("critique", "moyen", "bas")));
        getAs(SAFETY, "/api/staff/safety/reviewers").andExpect(jsonPath("$", contains("SR-01", "SR-02")));
    }

    @Test
    void resolvingAnEventMeasuresTheDelayAndReopeningClearsIt() throws Exception {
        putAs(SAFETY, EVENTS + "/critique", update("SR-02", "In progress", null)).andExpect(status().isOk())
                .andExpect(jsonPath("$.reviewerId").value("SR-02"))
                .andExpect(jsonPath("$.resolutionMinutes").value(nullValue()));
        putAs(SAFETY, EVENTS + "/critique", update("SR-02", "Resolved", "Human contacted"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resolutionMinutes").value(90));
        String resolvedAt = safetyEventRepository.findById("critique").orElseThrow().getResolvedAt();
        // Clore ne change pas l'heure de résolution.
        putAs(SAFETY, EVENTS + "/critique", update("SR-02", "Closed", "Human contacted"))
                .andExpect(status().isOk());
        assertEquals(resolvedAt, safetyEventRepository.findById("critique").orElseThrow().getResolvedAt());
        putAs(SAFETY, EVENTS + "/critique", update("SR-01", "In progress", null)).andExpect(status().isOk())
                .andExpect(jsonPath("$.resolvedAt").value(nullValue()));
    }

    @Test
    void incompleteFollowUpIsRefused() throws Exception {
        putAs(SAFETY, EVENTS + "/bas", update(null, "In progress", null)).andExpect(status().isBadRequest());
        putAs(SAFETY, EVENTS + "/bas", update("SR-01", "Resolved", null)).andExpect(status().isBadRequest());
        // Un relecteur clinique n'est pas un référent sécurité.
        putAs(SAFETY, EVENTS + "/bas", update("CR-01", "Open", null)).andExpect(status().isBadRequest());
        putAs(SAFETY, EVENTS + "/bas", update("SR-01", "Perdu", null)).andExpect(status().isBadRequest());
        putAs(SAFETY, EVENTS + "/absent", update("SR-01", "Open", null)).andExpect(status().isNotFound());
    }

    @Test
    void everyAccessIsLogged() throws Exception {
        long before = accessLogRepository.count();
        getAs(SAFETY, EVENTS);
        getAs(SAFETY, EVENTS + "/bas");
        putAs(SAFETY, EVENTS + "/bas", update("SR-01", "In progress", null));
        assertEquals(before + 3, accessLogRepository.count());
    }
}
