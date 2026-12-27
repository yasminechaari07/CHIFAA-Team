package tn.chifaa.api.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

/** Espace admin : créer, modifier, désactiver et réactiver les comptes de l'équipe. */
class StaffAdminTest extends StaffTestBase {

    private static final String ACCOUNTS = "/api/staff/admin/accounts";
    private static final String CHOSEN = "mot-de-passe-choisi";

    private static String account(String login, String password, String role) {
        return "{\"login\":\"" + login + "\",\"password\":\"" + password + "\",\"role\":\"" + role + "\"}";
    }

    private ResultActions login(String login, String password) throws Exception {
        return mvc.perform(post("/api/staff/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"" + login + "\",\"password\":\"" + password + "\"}"));
    }

    @Test
    void accountOpensItsSpaceOnlyWhileItIsActive() throws Exception {
        String body = postAs(ADMIN, ACCOUNTS, account("Nouvelle@chifaa.test", CHOSEN, "Content team"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.login").value("nouvelle@chifaa.test"))
                .andExpect(jsonPath("$.active").value(true))
                .andReturn().getResponse().getContentAsString();
        String id = body.replaceAll(".*\"staffId\":\"([^\"]+)\".*", "$1");
        login("nouvelle@chifaa.test", CHOSEN).andExpect(status().isOk())
                .andExpect(jsonPath("$.staffId").value(id));
        getAs(id, "/api/staff/content/sheets").andExpect(status().isOk());

        postAs(ADMIN, ACCOUNTS + "/" + id + "/deactivate", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
        // Ni nouvelle connexion, ni jeton encore en circulation.
        login("nouvelle@chifaa.test", CHOSEN).andExpect(status().isUnauthorized());
        getAs(id, "/api/staff/content/sheets").andExpect(status().isForbidden());
        // Le compte reste dans la liste, et son identifiant reste pris.
        getAs(ADMIN, ACCOUNTS).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.staffId == '" + id + "')].active").value(false))
                .andExpect(content().string(not(containsString("$2"))))
                .andExpect(content().string(not(containsString("assword"))));
        postAs(ADMIN, ACCOUNTS, account("nouvelle@chifaa.test", CHOSEN, "Content team"))
                .andExpect(status().isConflict());

        // Réactivé : même rôle, même mot de passe.
        postAs(ADMIN, ACCOUNTS + "/" + id + "/reactivate", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(true));
        login("nouvelle@chifaa.test", CHOSEN).andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("Content team"));
        getAs(id, "/api/staff/content/sheets").andExpect(status().isOk());
    }

    @Test
    void changesApplyImmediately() throws Exception {
        String body = postAs(ADMIN, ACCOUNTS, account("avant@chifaa.test", CHOSEN, "Content team"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String id = body.replaceAll(".*\"staffId\":\"([^\"]+)\".*", "$1");
        String path = ACCOUNTS + "/" + id;

        // Mot de passe vide : l'ancien reste valable. Le code ne change pas avec le rôle.
        putAs(ADMIN, path, account("Apres@chifaa.test", "", "Clinical reviewer")).andExpect(status().isOk())
                .andExpect(jsonPath("$.staffId").value(id))
                .andExpect(jsonPath("$.login").value("apres@chifaa.test"));
        login("avant@chifaa.test", CHOSEN).andExpect(status().isUnauthorized());
        login("apres@chifaa.test", CHOSEN).andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("Clinical reviewer"));
        getAs(id, "/api/staff/review/sheets").andExpect(status().isOk());
        getAs(id, "/api/staff/content/sheets").andExpect(status().isForbidden());

        putAs(ADMIN, path, account("apres@chifaa.test", "nouveau-mot-de-passe", "Clinical reviewer"))
                .andExpect(status().isOk());
        login("apres@chifaa.test", CHOSEN).andExpect(status().isUnauthorized());
        login("apres@chifaa.test", "nouveau-mot-de-passe").andExpect(status().isOk());

        // Une modification refusée ne change rien.
        putAs(ADMIN, path, account("contenu@chifaa.test", "autre-mot-de-passe", "Content team"))
                .andExpect(status().isConflict());
        putAs(ADMIN, path, account("apres@chifaa.test", "court", "Content team")).andExpect(status().isBadRequest());
        putAs(ADMIN, path, account("20123456", "", "Content team")).andExpect(status().isBadRequest());
        putAs(ADMIN, path, account("apres@chifaa.test", "", "Chef")).andExpect(status().isBadRequest());
        login("apres@chifaa.test", "nouveau-mot-de-passe").andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("Clinical reviewer"));
    }

    @Test
    void adminKeepsItsOwnRole() throws Exception {
        putAs(ADMIN, ACCOUNTS + "/" + ADMIN, account("admin@chifaa.test", "", "Content team"))
                .andExpect(status().isConflict());
        putAs(ADMIN, ACCOUNTS + "/" + ADMIN, account("admin@chifaa.test", "", "Admin")).andExpect(status().isOk());
        putAs(ADMIN, ACCOUNTS + "/ZZ-99", account("x@chifaa.test", "", "Admin")).andExpect(status().isNotFound());
        login("admin@chifaa.test", PASSWORD).andExpect(status().isOk());
    }

    @Test
    void invalidAccountsAreRefused() throws Exception {
        for (String refused : List.of(
                account("20123456", CHOSEN, "Content team"),
                account("", CHOSEN, "Content team"),
                account("refus@chifaa.test", "court", "Content team"),
                account("refus@chifaa.test", "é".repeat(37), "Content team"),
                account("refus@chifaa.test", CHOSEN, "Chef"))) {
            postAs(ADMIN, ACCOUNTS, refused).andExpect(status().isBadRequest());
        }
    }

    @Test
    void adminCannotDisableItselfNorAnUnknownAccount() throws Exception {
        postAs(ADMIN, ACCOUNTS + "/" + ADMIN + "/deactivate", null).andExpect(status().isConflict());
        postAs(ADMIN, ACCOUNTS + "/ZZ-99/deactivate", null).andExpect(status().isNotFound());
        postAs(ADMIN, ACCOUNTS + "/ZZ-99/reactivate", null).andExpect(status().isNotFound());
        getAs(ADMIN, ACCOUNTS).andExpect(status().isOk());
    }

    @Test
    void onlyAnAdminManagesAccounts() throws Exception {
        String wanted = account("intrus@chifaa.test", CHOSEN, "Admin");
        for (String staffId : List.of(STEWARD, CLINICIAN, SAFETY, CONTENT)) {
            postAs(staffId, ACCOUNTS, wanted).andExpect(status().isForbidden());
            postAs(staffId, ACCOUNTS + "/SR-02/deactivate", null).andExpect(status().isForbidden());
            putAs(staffId, ACCOUNTS + "/" + staffId, wanted).andExpect(status().isForbidden());
            postAs(staffId, ACCOUNTS + "/SR-02/reactivate", null).andExpect(status().isForbidden());
        }
        send(post(ACCOUNTS), userToken(), wanted).andExpect(status().isForbidden());
        mvc.perform(post(ACCOUNTS).contentType(MediaType.APPLICATION_JSON).content(wanted))
                .andExpect(status().isUnauthorized());
    }
}
