package tn.chifaa.api.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Annuaire : les deux filtres et la fiche. Services fictifs, aucun vrai numéro. */
@SpringBootTest
@AutoConfigureMockMvc
class DirectoryTest {

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) throws Exception {
        Path db = Files.createTempFile("chifaa-directory-test", ".db");
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + db + "?foreign_keys=on");
        registry.add("chifaa.crypto.aes-key", () -> "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=");
        registry.add("chifaa.crypto.hmac-key", () -> "ZmVkY2JhOTg3NjU0MzIxMGZlZGNiYTk4NzY1NDMyMTA=");
        registry.add("chifaa.jwt.key", () -> "YWJjZGVmMDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODk=");
    }

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void onlyTheServicesOfThisTest() {
        jdbc.update("delete from organisations");
        add("ORG-901", "oncologie", "TN-11");
        add("ORG-902", "fertilité", "TN-11");
        add("ORG-903", "fertilité", "TN-61");
    }

    private void add(String id, String type, String governorate) {
        jdbc.update("insert into organisations (org_id, org_name, service_type, governorate, verified_date)"
                + " values (?, ?, ?, ?, '2026-01-15')", id, "TEST - " + id, type, governorate);
    }

    private ResultActions list(String filters) throws Exception {
        return mvc.perform(get("/api/directory/services" + filters).with(jwt())).andExpect(status().isOk());
    }

    @Test
    void withoutFilterEveryServiceIsListed() throws Exception {
        list("").andExpect(jsonPath("$[*].orgId", contains("ORG-901", "ORG-902", "ORG-903")));
    }

    @Test
    void governorateFilter() throws Exception {
        list("?governorate=TN-11").andExpect(jsonPath("$[*].orgId", contains("ORG-901", "ORG-902")));
        list("?governorate=TN-83").andExpect(jsonPath("$", empty()));
    }

    @Test
    void serviceTypeFilter() throws Exception {
        list("?serviceType=fertilité").andExpect(jsonPath("$[*].orgId", contains("ORG-902", "ORG-903")));
        list("?serviceType=inconnu").andExpect(jsonPath("$", empty()));
    }

    @Test
    void bothFiltersTogether() throws Exception {
        list("?governorate=TN-61&serviceType=fertilité").andExpect(jsonPath("$[*].orgId", contains("ORG-903")));
        list("?governorate=TN-61&serviceType=oncologie").andExpect(jsonPath("$", empty()));
    }

    @Test
    void serviceHasAllItsDetails() throws Exception {
        jdbc.update("update organisations set contact_phone = '00000000', address = 'TEST - adresse',"
                + " cost = 'Free' where org_id = 'ORG-901'");
        jdbc.update("insert into organisation_languages values ('ORG-901', 'French'), ('ORG-901', 'Darija')");
        mvc.perform(get("/api/directory/services/ORG-901").with(jwt())).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("TEST - ORG-901"))
                .andExpect(jsonPath("$.address").value("TEST - adresse"))
                .andExpect(jsonPath("$.phone").value("00000000"))
                .andExpect(jsonPath("$.languages", contains("Darija", "French")))
                .andExpect(jsonPath("$.cost").value("Free"))
                .andExpect(jsonPath("$.verifiedDate").value("2026-01-15"));
        // Deux langues : le service n'apparaît pourtant qu'une fois dans la liste.
        list("?serviceType=oncologie").andExpect(jsonPath("$[*].orgId", contains("ORG-901")));
    }

    @Test
    void missingDetailsAreEmpty() throws Exception {
        mvc.perform(get("/api/directory/services/ORG-902").with(jwt())).andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").isEmpty())
                .andExpect(jsonPath("$.languages", empty()));
    }

    @Test
    void unknownServiceOrNoToken() throws Exception {
        mvc.perform(get("/api/directory/services/ORG-999").with(jwt())).andExpect(status().isNotFound());
        mvc.perform(get("/api/directory/services")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/directory/services/ORG-901")).andExpect(status().isUnauthorized());
    }
}
