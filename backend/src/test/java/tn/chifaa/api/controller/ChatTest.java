package tn.chifaa.api.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Compagnon : conversations et messages. Comptes et phrases fictifs. */
@SpringBootTest
@AutoConfigureMockMvc
class ChatTest {

    private static final String AMEL = "pid-fictif-amel";
    private static final String SONIA = "pid-fictif-sonia";

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) throws Exception {
        Path db = Files.createTempFile("chifaa-chat-test", ".db");
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + db + "?foreign_keys=on");
        registry.add("chifaa.crypto.aes-key", () -> "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=");
        registry.add("chifaa.crypto.hmac-key", () -> "ZmVkY2JhOTg3NjU0MzIxMGZlZGNiYTk4NzY1NDMyMTA=");
        registry.add("chifaa.jwt.key", () -> "YWJjZGVmMDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODk=");
    }

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void twoAccountsWithoutConversation() {
        jdbc.update("delete from safety_events");
        jdbc.update("update kb_items set approval_status = 'Clinically approved' where content_id = 'KB-0001'");
        jdbc.update("delete from users"); // Efface aussi les conversations et leurs messages.
        for (String userPid : new String[] {AMEL, SONIA}) {
            jdbc.update("insert into users (user_pid, age_band, governorate, preferred_language,"
                    + " age_confirmed_18plus) values (?, '60+', 'TN-11', 'French', 1)", userPid);
        }
    }

    private String openSession(String userPid) throws Exception {
        String body = mvc.perform(post("/api/chat/sessions").with(jwt().jwt(token -> token.subject(userPid))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return body.replaceAll(".*\"sessionId\":\"([^\"]+)\".*", "$1");
    }

    private ResultActions send(String userPid, String sessionId, String text) throws Exception {
        return mvc.perform(post("/api/chat/sessions/" + sessionId + "/messages")
                .with(jwt().jwt(token -> token.subject(userPid)))
                .contentType(MediaType.APPLICATION_JSON).content("{\"text\":\"" + text + "\"}"));
    }

    private ResultActions read(String userPid, String path) throws Exception {
        return mvc.perform(get("/api/chat/sessions" + path).with(jwt().jwt(token -> token.subject(userPid))));
    }

    @Test
    void messagesAreSavedAndReadInOrder() throws Exception {
        String session = openSession(AMEL);
        send(AMEL, session, " Question sur la fertilité ").andExpect(status().isCreated())
                .andExpect(jsonPath("$[0].senderRole").value("User"))
                .andExpect(jsonPath("$[0].messageText").value("Question sur la fertilité"))
                .andExpect(jsonPath("$[0].messageTimestamp").isNotEmpty())
                .andExpect(jsonPath("$[0].detectedLanguage").value("French"))
                .andExpect(jsonPath("$[0].topicTag").value("TMP-FERTILITY"));
        send(AMEL, session, "Merci").andExpect(status().isCreated())
                .andExpect(jsonPath("$[0].topicTag").isEmpty());
        read(AMEL, "/" + session + "/messages").andExpect(status().isOk())
                .andExpect(jsonPath("$[*].senderRole", contains("User", "AI", "User", "AI")))
                .andExpect(jsonPath("$[0].messageText").value("Question sur la fertilité"))
                .andExpect(jsonPath("$[2].messageText").value("Merci"));
    }

    @Test
    void sessionsGoFromNewestToOldest() throws Exception {
        String first = openSession(AMEL);
        String second = openSession(AMEL);
        openSession(AMEL); // Vide : absente de l'historique.
        send(AMEL, first, "Premier");
        send(AMEL, second, "Deuxième");
        read(AMEL, "").andExpect(status().isOk())
                .andExpect(jsonPath("$[*].sessionId", contains(second, first)))
                .andExpect(jsonPath("$[*].firstMessage", contains("Deuxième", "Premier")));
    }

    @Test
    void everyoneSeesOnlyHerOwnConversations() throws Exception {
        String session = openSession(AMEL);
        send(AMEL, session, "Bonjour").andExpect(status().isCreated());
        read(SONIA, "").andExpect(status().isOk()).andExpect(jsonPath("$", empty()));
        read(SONIA, "/" + session + "/messages").andExpect(status().isNotFound());
        send(SONIA, session, "Intrusion").andExpect(status().isNotFound());
        assertEquals(2, jdbc.queryForObject("select count(*) from messages", Integer.class));
    }

    @Test
    void emptyOrTooLongMessagesAreRefused() throws Exception {
        String session = openSession(AMEL);
        send(AMEL, session, "   ").andExpect(status().isBadRequest());
        send(AMEL, session, "a".repeat(1001)).andExpect(status().isBadRequest());
        assertEquals(0, jdbc.queryForObject("select count(*) from messages", Integer.class));
    }

    @Test
    void noTokenMeansUnauthorized() throws Exception {
        mvc.perform(get("/api/chat/sessions")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/chat/sessions")).andExpect(status().isUnauthorized());
    }

    private int countEvents() {
        return jdbc.queryForObject("select count(*) from safety_events", Integer.class);
    }

    @Test
    void privacyNoticeIsGivenWhenAConversationOpens() throws Exception {
        mvc.perform(post("/api/chat/sessions").with(jwt().jwt(token -> token.subject(AMEL))))
                .andExpect(jsonPath("$.privacyNotice", containsString("informations personnelles")))
                .andExpect(jsonPath("$.privacyNotice", containsString("معلومات شخصية")));
    }

    @Test
    void distressGivesResourcesAtOnceAndCreatesAnEvent() throws Exception {
        String session = openSession(AMEL);
        // Avec un sujet connu : la détresse passe quand même en premier.
        send(AMEL, session, "Fertilité et MOTCLÉ-TEST aujourd'hui").andExpect(status().isCreated())
                .andExpect(jsonPath("$[*].senderRole", contains("User", "AI")))
                .andExpect(jsonPath("$[*].distressFlag", contains(true, false)))
                .andExpect(jsonPath("$[1].messageText", containsString("TEST - ressources non valides")))
                .andExpect(jsonPath("$[1].messageText", containsString("ressource-test")));
        read(AMEL, "/" + session + "/messages")
                .andExpect(jsonPath("$[*].senderRole", contains("User", "AI")));

        assertEquals(1, countEvents());
        Map<String, Object> event = jdbc.queryForMap("select * from safety_events");
        assertEquals(AMEL, event.get("user_pid"));
        assertEquals(session, event.get("session_id"));
        assertEquals("Distress keyword", event.get("trigger_type"));
        assertEquals("High", event.get("severity"));
        assertEquals("Open", event.get("event_status"));
    }

    @Test
    void ordinaryMessageCreatesNoEvent() throws Exception {
        String session = openSession(AMEL);
        send(AMEL, session, "Bonjour").andExpect(jsonPath("$[*].senderRole", contains("User", "AI")))
                .andExpect(jsonPath("$[0].distressFlag").value(false));
        assertEquals(0, countEvents());
    }

    @Test
    void distressInSomeoneElsesConversationIsRefused() throws Exception {
        String session = openSession(AMEL);
        send(SONIA, session, "motcle-test").andExpect(status().isNotFound());
        assertEquals(0, countEvents());
    }

    @Test
    void medicalQuestionIsSentToTheCareTeam() throws Exception {
        String session = openSession(AMEL);
        for (String question : new String[] {"Quelle dose dois-je prendre ?", "Est-ce que j'ai un cancer ?"}) {
            send(AMEL, session, question).andExpect(status().isCreated())
                    .andExpect(jsonPath("$[*].senderRole", contains("User", "AI")))
                    .andExpect(jsonPath("$[1].messageText", containsString("équipe soignante")))
                    .andExpect(jsonPath("$[1].messageText", containsString("فريقكِ الطبي")));
        }
        assertEquals(0, countEvents());
        assertEquals(4, jdbc.queryForObject("select count(*) from messages", Integer.class));
    }

    @Test
    void distressComesBeforeAMedicalQuestion() throws Exception {
        String session = openSession(AMEL);
        send(AMEL, session, "Quelle dose ? motcle-test").andExpect(status().isCreated())
                .andExpect(jsonPath("$[*].senderRole", contains("User", "AI")))
                .andExpect(jsonPath("$[1].messageText", containsString("ressource-test")));
        assertEquals(1, countEvents());
    }

    private String text(String contentId) {
        return jdbc.queryForObject("select content_text from kb_items where content_id = ?", String.class, contentId);
    }

    @Test
    void answerIsTheExactTextOfAVisibleSheet() throws Exception {
        String session = openSession(AMEL);
        send(AMEL, session, "Comment préparer mon rendez-vous ?").andExpect(status().isCreated())
                .andExpect(jsonPath("$[0].topicTag").value("TMP-APPOINTMENTS"))
                .andExpect(jsonPath("$[1].contentId").value("KB-0001"))
                .andExpect(jsonPath("$[1].messageText", containsString(text("KB-0001"))))
                .andExpect(jsonPath("$[1].messageText", containsString("Contenu fictif – non validé")))
                .andExpect(jsonPath("$[1].directorySuggested").value(false));
        send(AMEL, session, "كيف أستعد للموعد؟").andExpect(jsonPath("$[1].contentId").value("KB-0008"));
    }

    @Test
    void nothingFoundIsSaidAndTheDirectoryIsSuggested() throws Exception {
        String session = openSession(AMEL);
        // « démonstration » n'existe que dans les fiches brouillon, expirée et retirée.
        for (String question : new String[] {"démonstration", "Recette de gâteau au chocolat", "Bonjour"}) {
            send(AMEL, session, question).andExpect(jsonPath("$[1].contentId").isEmpty())
                    .andExpect(jsonPath("$[1].messageText", containsString("Je n'ai pas trouvé de fiche")))
                    .andExpect(jsonPath("$[1].directorySuggested").value(true));
        }
    }

    @Test
    void retiredSheetDisappearsFromAnswersAndHistory() throws Exception {
        String session = openSession(AMEL);
        send(AMEL, session, "Comment préparer mon rendez-vous ?");
        jdbc.update("update kb_items set approval_status = 'Retired' where content_id = 'KB-0001'");
        read(AMEL, "/" + session + "/messages").andExpect(jsonPath("$[1].contentId").isEmpty())
                .andExpect(jsonPath("$[1].messageText", containsString("n'est plus disponible")));
        // La recherche passe à une autre fiche, toujours visible.
        send(AMEL, session, "rendez-vous").andExpect(jsonPath("$[1].contentId").value("KB-0002"));
    }

    private ResultActions rate(String userPid, String session, String messageId, String rating) throws Exception {
        return mvc.perform(put("/api/chat/sessions/" + session + "/messages/" + messageId + "/feedback")
                .with(jwt().jwt(token -> token.subject(userPid)))
                .contentType(MediaType.APPLICATION_JSON).content("{\"rating\":" + rating + "}"));
    }

    private String messageId(String senderRole) {
        return jdbc.queryForObject("select message_id from messages where sender_role = ?", String.class, senderRole);
    }

    @Test
    void answerIsRatedFromOneToFiveAndCanBeChanged() throws Exception {
        String session = openSession(AMEL);
        send(AMEL, session, "Bonjour").andExpect(jsonPath("$[1].userFeedback").isEmpty());
        String answer = messageId("AI");
        for (String wrong : new String[] {"0", "6", "null"}) {
            rate(AMEL, session, answer, wrong).andExpect(status().isBadRequest());
        }
        rate(AMEL, session, answer, "2").andExpect(status().isNoContent());
        rate(AMEL, session, answer, "5").andExpect(status().isNoContent());
        read(AMEL, "/" + session + "/messages").andExpect(jsonPath("$[1].userFeedback").value(5));
    }

    @Test
    void onlyHerOwnAnswersCanBeRated() throws Exception {
        String session = openSession(AMEL);
        send(AMEL, session, "Bonjour");
        rate(SONIA, session, messageId("AI"), "1").andExpect(status().isNotFound());
        rate(SONIA, openSession(SONIA), messageId("AI"), "1").andExpect(status().isNotFound());
        rate(AMEL, session, messageId("User"), "1").andExpect(status().isNotFound());
        assertEquals(0, jdbc.queryForObject(
                "select count(*) from messages where user_feedback is not null", Integer.class));
    }
}
