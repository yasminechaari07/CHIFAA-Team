package com.example.projet_chifaa.companion;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONException;
import org.junit.Test;

import java.util.List;

/** Messages reçus du serveur. Textes fictifs. */
public class ChatMessageTest {

    @Test
    public void questionAndAnswerAreRead() throws JSONException {
        List<ChatMessage> messages = ChatMessage.listFromJson("["
                + "{\"messageId\":\"m1\",\"senderRole\":\"User\",\"messageText\":\"Question fictive\","
                + "\"contentId\":null,\"directorySuggested\":false,\"userFeedback\":null},"
                + "{\"messageId\":\"m2\",\"senderRole\":\"AI\",\"messageText\":\"Réponse fictive\","
                + "\"contentId\":\"KB-0001\",\"directorySuggested\":false,\"userFeedback\":4},"
                + "{\"messageId\":\"m3\",\"senderRole\":\"AI\",\"messageText\":\"Rien trouvé\","
                + "\"contentId\":null,\"directorySuggested\":true,\"userFeedback\":null}]");
        assertTrue(messages.get(0).fromUser);
        assertNull(messages.get(0).sheetId);
        assertFalse(messages.get(1).fromUser);
        assertEquals("KB-0001", messages.get(1).sheetId);
        assertEquals(4, messages.get(1).rating);
        assertTrue(messages.get(2).directorySuggested);
        assertEquals(0, messages.get(2).rating); // Pas encore notée.
    }
}
