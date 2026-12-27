package tn.chifaa.api.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import tn.chifaa.api.config.DataRequestStatusMigration;
import tn.chifaa.api.security.IdentityCrypto;

/** M7 : consentements, export et demande de suppression. Données fictives. */
class MyDataTest extends StaffTestBase {

    private static final String MY_DATA = "/api/my-data/";
    private static final String GIVEN_AT = "2026-01-02T10:00:00Z";

    @Autowired JdbcTemplate jdbc;
    @Autowired IdentityCrypto crypto;

    private String amel;
    private String amelPid;
    private String sonia;

    @BeforeEach
    void twoUsers() {
        jdbc.update("delete from survey_responses");
        jdbc.update("delete from consents");
        jdbc.update("delete from identities");
        amel = userToken();
        amelPid = pidOf(amel);
        sonia = userToken();
        addConsent("CS-00001", amelPid, "Service use");
        addConsent("CS-00002", amelPid, "Health data");
        addConsent("CS-00003", pidOf(sonia), "Service use");
    }

    private static String pidOf(String token) {
        String claims = new String(java.util.Base64.getUrlDecoder().decode(token.split("\\.")[1]),
                StandardCharsets.UTF_8);
        return claims.replaceAll(".*\"sub\":\"([^\"]+)\".*", "$1");
    }

    private void addConsent(String id, String userPid, String purpose) {
        jdbc.update("insert into consents values (?, ?, ?, 'v0.1', 'Given', ?, null, 'In-app')",
                id, userPid, purpose, GIVEN_AT);
    }

    private String consentStatus(String id) {
        return jdbc.queryForObject("select consent_status from consents where consent_id = ?", String.class, id);
    }

    @Test
    void eachConsentIsWithdrawnSeparately() throws Exception {
        send(get(MY_DATA + "consents"), amel, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].purpose").value("Health data"))
                .andExpect(jsonPath("$[1].status").value("Given"));
        send(get("/api/health/access"), amel, null).andExpect(status().isNoContent());

        send(post(MY_DATA + "consents/CS-00002/withdraw"), amel, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Withdrawn"))
                .andExpect(jsonPath("$.withdrawnAt").isNotEmpty());
        assertEquals("Withdrawn", consentStatus("CS-00002"));
        assertEquals("Given", consentStatus("CS-00001"));
        send(get("/api/health/access"), amel, null).andExpect(status().isForbidden());
        send(post(MY_DATA + "consents/CS-00002/withdraw"), amel, null).andExpect(status().isConflict());
        // Le responsable des données voit le retrait.
        getAs(STEWARD, "/api/staff/data/consents")
                .andExpect(jsonPath("$[?(@.consentId == 'CS-00002' && @.status == 'Withdrawn')]").exists());
    }

    @Test
    void nobodyTouchesTheConsentOfAnotherUser() throws Exception {
        send(post(MY_DATA + "consents/CS-00003/withdraw"), amel, null).andExpect(status().isNotFound());
        assertEquals("Given", consentStatus("CS-00003"));
        for (String path : new String[] {"consents", "export?format=json", "export?format=csv"}) {
            mvc.perform(get(MY_DATA + path)).andExpect(status().isUnauthorized());
            getAs(STEWARD, MY_DATA + path).andExpect(status().isForbidden());
        }
    }

    private void fillAmel() {
        jdbc.update("insert into identities (identity_record_id, user_pid, phone_number_enc, phone_hash,"
                + " display_name_enc) values (?, ?, ?, ?, ?)", "ID-" + amelPid, amelPid,
                crypto.encrypt("+21600000001"), crypto.hash("+21600000001"), crypto.encrypt("\u0623\u0645\u0644"));
        jdbc.update("insert into health_profiles (user_pid, cancer_type, health_consent_version)"
                + " values (?, 'Breast', 'v0.1')", amelPid);
        jdbc.update("insert into health_profile_treatments values (?, 'Surgery')", amelPid);
        jdbc.update("insert into health_checkins values (?, ?, '2026-01-02')", "CK-" + amelPid, amelPid);
        jdbc.update("insert into checkin_side_effects values (?, 'TEST-EFFECT')", "CK-" + amelPid);
        jdbc.update("insert into chat_sessions (session_id, user_pid, channel, started_at) values (?, ?, 'App', ?)",
                "CH-" + amelPid, amelPid, GIVEN_AT);
        jdbc.update("insert into messages (message_id, session_id, sender_role, message_timestamp, message_text)"
                + " values (?, ?, 'User', ?, ?)", "MSG-" + amelPid, "CH-" + amelPid, GIVEN_AT,
                "=1+1;\"cit\u00e9\"\nligne 2");
        jdbc.update("insert into game_attempts (attempt_id, user_pid, module_id, attempt_number, completion_status)"
                + " values (?, ?, 'GM-01', 1, 'Started')", "GA-" + amelPid, amelPid);
        jdbc.update("insert into survey_responses (response_id, user_pid, consent_id, survey_wave, survey_date,"
                + " open_comments) values (?, ?, 'CS-00001', 'W1', '2026-01-02', 'TEST-COMMENT')",
                "SR-" + amelPid, amelPid);
    }

    @Test
    void jsonExportHoldsAllHerDataAndOnlyHers() throws Exception {
        fillAmel();
        // Ses données de santé restent dans son export, même après le retrait.
        send(post(MY_DATA + "consents/CS-00002/withdraw"), amel, null).andExpect(status().isOk());
        send(get(MY_DATA + "export?format=json"), amel, null).andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("chifaa-mes-donnees.json")))
                .andExpect(jsonPath("$.profile.userPid").value(amelPid))
                .andExpect(jsonPath("$.identity.phone").value("+21600000001"))
                .andExpect(jsonPath("$.identity.nickname").value("\u0623\u0645\u0644"))
                .andExpect(jsonPath("$.consents.length()").value(2))
                .andExpect(jsonPath("$.healthProfile.journey.cancerType").value("Breast"))
                .andExpect(jsonPath("$.healthCheckins[0].sideEffects[0]").value("TEST-EFFECT"))
                .andExpect(jsonPath("$.healthCheckins[0].checkinDate").value("2026-01-02"))
                .andExpect(jsonPath("$.conversations[0].messages[0].sender").value("User"))
                .andExpect(jsonPath("$.gameAttempts[0].attemptNumber").value(1))
                .andExpect(jsonPath("$.surveys[0].comments").value("TEST-COMMENT"))
                .andExpect(content().string(not(containsString(crypto.hash("+21600000001")))))
                .andExpect(content().string(not(containsString(pidOf(sonia)))));
        // Un compte presque vide s'exporte aussi.
        send(get(MY_DATA + "export?format=json"), sonia, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.identity").isEmpty())
                .andExpect(content().string(not(containsString(amelPid))));
    }

    @Test
    void csvExportOpensSafelyInASpreadsheet() throws Exception {
        fillAmel();
        byte[] file = send(get(MY_DATA + "export?format=csv"), amel, null).andExpect(status().isOk())
                .andExpect(header().string("Content-Type", startsWith("text/csv")))
                .andExpect(header().string("Content-Disposition", containsString("chifaa-mes-donnees.csv")))
                .andReturn().getResponse().getContentAsByteArray();
        String csv = new String(file, StandardCharsets.UTF_8);
        assertEquals(0, csv.indexOf("\uFEFF\"section\";\"enregistrement\";\"champ\";\"valeur\"\r\n"));
        for (String line : new String[] {
                "\"identity\";\"1\";\"phone\";\"'+21600000001\"",
                "\"identity\";\"1\";\"nickname\";\"\u0623\u0645\u0644\"",
                "\"consents\";\"2\";\"purpose\";\"Health data\"",
                "\"healthProfile\";\"1\";\"journey.treatments\";\"Surgery\"",
                "\"healthCheckins\";\"1\";\"checkinDate\";\"2026-01-02\"",
                // Formule neutralisée, guillemets doublés, saut de ligne gardé.
                "\"conversations\";\"1\";\"messages.1.text\";\"'=1+1;\"\"cit\u00e9\"\"\nligne 2\""}) {
            assertEquals(true, csv.contains(line + "\r\n"), line + " absent de :\n" + csv);
        }
    }

    @Test
    void unknownFormatIsRefused() throws Exception {
        send(get(MY_DATA + "export?format=xml"), amel, null).andExpect(status().isBadRequest());
        send(get(MY_DATA + "export"), amel, null).andExpect(status().isBadRequest());
    }

    private String requestStatus(String id) {
        return jdbc.queryForObject("select status from data_requests where request_id = ?", String.class, id);
    }

    @Test
    void deletionRequestIsPendingAndDeletesNothingByItself() throws Exception {
        String id = send(post(MY_DATA + "requests"), amel, "{\"type\":\"Deletion request\"}")
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString()
                .replaceAll(".*\"requestId\":\"([^\"]+)\".*", "$1");
        assertEquals("PENDING", requestStatus(id));
        send(get("/api/v1/auth/me"), amel, null).andExpect(status().isOk());

        String path = "/api/staff/data/requests/" + id;
        getAs(STEWARD, path).andExpect(jsonPath("$.status").value("PENDING"));
        postAs(STEWARD, path + "/take", null).andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        assertEquals("IN_PROGRESS", requestStatus(id));
        send(get("/api/v1/auth/me"), amel, null).andExpect(status().isOk());

        postAs(STEWARD, path + "/delete-account", "{\"confirmation\":\"" + id + "\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CLOSED"));
        assertEquals("CLOSED", requestStatus(id));
        send(get("/api/v1/auth/me"), amel, null).andExpect(status().isUnauthorized());
    }

    @Test
    void refusedRequestIsClosedAndKeepsTheAccount() throws Exception {
        String id = send(post(MY_DATA + "requests"), amel, "{\"type\":\"Deletion request\"}").andReturn()
                .getResponse().getContentAsString().replaceAll(".*\"requestId\":\"([^\"]+)\".*", "$1");
        postAs(STEWARD, "/api/staff/data/requests/" + id + "/close",
                "{\"outcome\":\"TEST\",\"inpdpNotified\":false}").andExpect(jsonPath("$.status").value("CLOSED"));
        assertEquals("CLOSED", requestStatus(id));
        send(get("/api/v1/auth/me"), amel, null).andExpect(status().isOk());
    }

    @Test
    void fictionalRequestsGetTheRightStatusAtStartup() {
        assertEquals("CLOSED", requestStatus("REQ-902"));
    }

    /** Base créée avant la colonne : les anciennes demandes gardent tout et reçoivent leur statut. */
    @Test
    void olderDatabaseIsMigratedOnce(@TempDir Path folder) {
        JdbcTemplate old = new JdbcTemplate(new DriverManagerDataSource("jdbc:sqlite:" + folder.resolve("old.db")));
        old.execute("create table data_requests (request_id TEXT PRIMARY KEY, handled_by TEXT, closed_at TEXT)");
        old.update("insert into data_requests values ('REQ-001', null, null), ('REQ-002', 'DS-01', null),"
                + " ('REQ-003', 'DS-01', '2026-01-02T10:00:00Z')");
        DataRequestStatusMigration migration = new DataRequestStatusMigration(old);
        migration.migrate();
        migration.migrate();
        assertEquals(java.util.List.of("PENDING", "IN_PROGRESS", "CLOSED"),
                old.queryForList("select status from data_requests order by request_id", String.class));
    }
}
