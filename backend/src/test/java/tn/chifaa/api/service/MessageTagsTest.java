package tn.chifaa.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

/** Langue et sujet d'un message. Phrases fictives. */
class MessageTagsTest {

    @Test
    void languageComesFromTheScriptAndTheProfile() {
        assertEquals("French", MessageTags.language("Bonjour, j'ai une question", "Darija"));
        assertEquals("French", MessageTags.language("Rendez-vous le 3 mars à 9h", "Darija"));
        assertEquals("Darija", MessageTags.language("n7eb nes2el", "French"));
        assertEquals("MSA", MessageTags.language("لدي سؤال", "French"));
        assertEquals("Darija", MessageTags.language("عندي سؤال", "Darija"));
        assertEquals("Mixed", MessageTags.language("Bonjour عندي سؤال", "French"));
        assertNull(MessageTags.language("123 ?", "French"));
    }

    @Test
    void topicNeedsTheNameOfExactlyOneTopic() {
        assertEquals("TMP-FERTILITY", MessageTags.topic("Une question sur la FERTILITE"));
        assertEquals("TMP-FERTILITY", MessageTags.topic("سؤال عن الخصوبة"));
        assertNull(MessageTags.topic("Bonjour"));
        assertNull(MessageTags.topic("Fertilité et émotions"));
    }
}
