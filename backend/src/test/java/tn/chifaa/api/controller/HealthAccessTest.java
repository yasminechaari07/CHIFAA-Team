package tn.chifaa.api.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

/** Accès à l'espace santé selon le consentement. */
class HealthAccessTest extends HealthTestBase {

    private void checkAccess(String userPid, int expectedStatus) throws Exception {
        mvc.perform(get("/api/health/access").with(jwt().jwt(token -> token.subject(userPid))))
                .andExpect(status().is(expectedStatus));
    }

    @Test
    void givenConsentOpensOnlyHerOwnSpace() throws Exception {
        addConsent("CS-00003", AMEL, "Health data", "Given", "2026-01-01T10:00:00Z");
        checkAccess(AMEL, 204);
        checkAccess(SONIA, 403);
    }

    @Test
    void missingConsentIsRefused() throws Exception {
        checkAccess(AMEL, 403);
    }

    @Test
    void withdrawnConsentIsRefusedEvenAfterAnOlderAgreement() throws Exception {
        addConsent("CS-00003", AMEL, "Health data", "Given", "2026-01-01T10:00:00Z");
        addConsent("CS-00004", AMEL, "Health data", "Withdrawn", "2026-02-01T10:00:00Z");
        checkAccess(AMEL, 403);
    }

    @Test
    void expiredConsentIsRefused() throws Exception {
        addConsent("CS-00003", AMEL, "Health data", "Expired", "2026-01-01T10:00:00Z");
        checkAccess(AMEL, 403);
    }

    @Test
    void consentGivenAgainIsAccepted() throws Exception {
        addConsent("CS-00003", AMEL, "Health data", "Withdrawn", "2026-01-01T10:00:00Z");
        addConsent("CS-00004", AMEL, "Health data", "Given", "2026-02-01T10:00:00Z");
        checkAccess(AMEL, 204);
    }

    @Test
    void noTokenMeansUnauthorized() throws Exception {
        addConsent("CS-00003", AMEL, "Health data", "Given", "2026-01-01T10:00:00Z");
        mvc.perform(get("/api/health/access")).andExpect(status().isUnauthorized());
    }
}
