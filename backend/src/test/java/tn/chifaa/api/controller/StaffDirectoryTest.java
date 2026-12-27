package tn.chifaa.api.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import tn.chifaa.api.entity.Organisation;
import tn.chifaa.api.repository.OrganisationRepository;

/** B4 : annuaire et alerte des 12 mois ; modules du jeu. */
class StaffDirectoryTest extends StaffTestBase {

    private static final String SERVICES = "/api/staff/content/services";
    private static final String MODULES = "/api/staff/content/modules";

    @Autowired OrganisationRepository organisationRepository;

    private static LocalDate today() {
        return LocalDate.now(ZoneId.of("Africa/Tunis"));
    }

    private static String service(String name, String method) {
        return "{\"name\":\"" + name + "\",\"serviceType\":\"pairs\",\"governorate\":\"TN-11\","
                + "\"address\":\"TEST\",\"phone\":\"00000000\",\"languages\":[\"French\",\"Darija\"],"
                + "\"cost\":\"Free\",\"verificationMethod\":" + (method == null ? "null" : "\"" + method + "\"") + "}";
    }

    private void setVerified(String orgId, LocalDate date) {
        Organisation organisation = organisationRepository.search(null, null).stream()
                .filter(item -> item.getOrgId().equals(orgId)).findFirst().orElseThrow();
        organisation.setVerifiedDate(date.toString());
        organisationRepository.save(organisation);
    }

    @Test
    void alertStartsAfterTwelveMonthsAndStopsOnceVerified() throws Exception {
        setVerified("ORG-901", today().minusMonths(12));
        getAs(CONTENT, SERVICES + "/ORG-901").andExpect(jsonPath("$.verificationOverdue").value(false));
        setVerified("ORG-901", today().minusMonths(12).minusDays(1));
        getAs(CONTENT, SERVICES + "/ORG-901").andExpect(jsonPath("$.verificationOverdue").value(true));
        // Les services à revérifier sont en tête de liste.
        getAs(CONTENT, SERVICES).andExpect(jsonPath("$[0].orgId").value("ORG-901"));

        // Modifier la fiche ne vaut pas vérification.
        putAs(CONTENT, SERVICES + "/ORG-901", service("TEST - renommé", null)).andExpect(status().isOk())
                .andExpect(jsonPath("$.verificationOverdue").value(true))
                .andExpect(jsonPath("$.languages", contains("Darija", "French")));
        postAs(CONTENT, SERVICES + "/ORG-901/verify", "{\"verificationMethod\":\"Phone call\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verifiedDate").value(today().toString()))
                .andExpect(jsonPath("$.verificationOverdue").value(false));
    }

    @Test
    void newServiceNeedsAVerificationAndIsThenVisibleToUsers() throws Exception {
        postAs(CONTENT, SERVICES, service("TEST - nouveau", null)).andExpect(status().isBadRequest());
        postAs(CONTENT, SERVICES, service("TEST - nouveau", "Site visit")).andExpect(status().isCreated())
                .andExpect(jsonPath("$.orgId").value("ORG-001"));
        send(get("/api/directory/services/ORG-001"), userToken(), null)
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("TEST - nouveau"));
        postAs(CONTENT, SERVICES, service("TEST", "Site visit").replace("TN-11", "Paris"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void usersOnlySeeActiveModules() throws Exception {
        String user = userToken();
        String created = postAs(CONTENT, MODULES, "{\"title\":\"Module\",\"topic\":\"TMP-RIGHTS\",\"active\":true}")
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()
                .replaceAll(".*\"moduleId\":\"([^\"]+)\".*", "$1");
        send(get("/api/game/modules"), user, null).andExpect(jsonPath("$[*].moduleId", hasItem(created)));
        putAs(CONTENT, MODULES + "/" + created, "{\"title\":\"Module\",\"topic\":\"TMP-RIGHTS\",\"active\":false}")
                .andExpect(status().isOk());
        send(get("/api/game/modules"), user, null).andExpect(jsonPath("$[*].moduleId", not(hasItem(created))));
        getAs(CONTENT, MODULES).andExpect(jsonPath("$[*].moduleId", hasItem(created)));
    }
}
