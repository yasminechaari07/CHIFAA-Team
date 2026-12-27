package tn.chifaa.api.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** B2 : brouillon, relecture clinique, versions. */
class SheetWorkflowTest extends StaffTestBase {

    private static final String WRITE = "/api/staff/content/sheets";
    private static final String REVIEW = "/api/staff/review/sheets/";

    private static String sheet(String title) {
        return "{\"title\":\"" + title + "\",\"topic\":\"TMP-RIGHTS\",\"language\":\"French\","
                + "\"contentText\":\"Texte fictif\",\"sourceReference\":\"Source fictive\",\"evidenceLevel\":\"Low\"}";
    }

    private static String approval(String version, LocalDate review, LocalDate expiry) {
        return "{\"contentVersion\":\"" + version + "\",\"reviewDate\":\"" + review
                + "\",\"expiryDate\":\"" + expiry + "\"}";
    }

    private static String approval(String version) {
        return approval(version, LocalDate.now().minusDays(1), LocalDate.now().plusYears(1));
    }

    private static String idIn(ResultActions result) throws Exception {
        return result.andReturn().getResponse().getContentAsString()
                .replaceAll(".*\"contentId\":\"(KB-[0-9]{4})\".*", "$1");
    }

    private String create(String title) throws Exception {
        return idIn(postAs(CONTENT, WRITE, sheet(title)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("Draft"))
                .andExpect(jsonPath("$.contentVersion").value("v1.0")));
    }

    /** 200 si une utilisatrice peut lire la fiche, 404 sinon. */
    private int userStatus(String contentId) throws Exception {
        return send(get("/api/library/sheets/" + contentId), userToken(), null)
                .andReturn().getResponse().getStatus();
    }

    @Test
    void sheetIsOnlyPublishedAfterClinicalApproval() throws Exception {
        String id = create("Nouvelle fiche");
        assertEquals(404, userStatus(id));

        postAs(CLINICIAN, REVIEW + id + "/approve", approval("v1.0")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Clinically approved"))
                .andExpect(jsonPath("$.reviewerId").value(CLINICIAN))
                .andExpect(jsonPath("$.reviewDate").value(LocalDate.now().minusDays(1).toString()))
                .andExpect(jsonPath("$.expiryDate").value(LocalDate.now().plusYears(1).toString()));
        assertEquals(200, userStatus(id));

        postAs(CLINICIAN, REVIEW + id + "/retire", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Retired"));
        assertEquals(404, userStatus(id));
        postAs(CLINICIAN, REVIEW + id + "/retire", null).andExpect(status().isConflict());
    }

    @Test
    void changingAnApprovedSheetCreatesANewVersionToApprove() throws Exception {
        String first = create("Version 1");
        postAs(CLINICIAN, REVIEW + first + "/approve", approval("v1.0")).andExpect(status().isOk());

        String second = idIn(putAs(CONTENT, WRITE + "/" + first, sheet("Version 2")).andExpect(status().isOk())
                .andExpect(jsonPath("$.contentVersion").value("v2.0"))
                .andExpect(jsonPath("$.status").value("Draft")));
        // L'ancienne version reste publiée, sans changement, en attendant l'approbation.
        assertEquals(200, userStatus(first));
        assertEquals(404, userStatus(second));
        getAs(CONTENT, WRITE + "/" + first).andExpect(jsonPath("$.title").value("Version 1"))
                .andExpect(jsonPath("$.supersededBy").value(second));
        putAs(CONTENT, WRITE + "/" + first, sheet("Encore")).andExpect(status().isConflict());

        postAs(CLINICIAN, REVIEW + second + "/approve", approval("v2.0")).andExpect(status().isOk());
        assertEquals(404, userStatus(first));
        assertEquals(200, userStatus(second));
    }

    @Test
    void refusedNewVersionLeavesTheOldOnePublishedAndEditable() throws Exception {
        String first = create("Version 1");
        postAs(CLINICIAN, REVIEW + first + "/approve", approval("v1.0")).andExpect(status().isOk());
        String second = idIn(putAs(CONTENT, WRITE + "/" + first, sheet("Version 2")));
        postAs(CLINICIAN, REVIEW + second + "/retire", null).andExpect(status().isOk());
        assertEquals(200, userStatus(first));
        putAs(CONTENT, WRITE + "/" + first, sheet("Version 3")).andExpect(status().isOk());
    }

    @Test
    void reviewerCannotApproveATextChangedSinceReading() throws Exception {
        String id = create("Brouillon");
        putAs(CONTENT, WRITE + "/" + id, sheet("Brouillon modifié")).andExpect(status().isOk())
                .andExpect(jsonPath("$.contentId").value(id))
                .andExpect(jsonPath("$.contentVersion").value("v1.1"));
        postAs(CLINICIAN, REVIEW + id + "/approve", approval("v1.0")).andExpect(status().isConflict());
        postAs(CLINICIAN, REVIEW + id + "/approve", approval("v1.1")).andExpect(status().isOk());
    }

    @Test
    void impossibleDatesAndIncompleteSheetsAreRefused() throws Exception {
        String id = create("Dates");
        LocalDate today = LocalDate.now();
        postAs(CLINICIAN, REVIEW + id + "/approve", approval("v1.0", today.plusDays(2), today.plusYears(1)))
                .andExpect(status().isBadRequest());
        postAs(CLINICIAN, REVIEW + id + "/approve", approval("v1.0", today.minusYears(1), today.minusDays(2)))
                .andExpect(status().isBadRequest());
        postAs(CONTENT, WRITE, sheet(" ")).andExpect(status().isBadRequest());
        getAs(CLINICIAN, REVIEW + "KB-9999").andExpect(status().isNotFound());
    }
}
