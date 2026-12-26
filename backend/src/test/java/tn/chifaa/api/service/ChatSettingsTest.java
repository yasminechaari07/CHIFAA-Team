package tn.chifaa.api.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Valeurs provisoires du compagnon. */
class ChatSettingsTest {

    @Test
    void keywordIsFoundWhateverTheCaseAndAccents() {
        assertTrue(ChatSettings.isDistress("un MotClé-Test ici"));
        assertFalse(ChatSettings.isDistress("motcle puis test"));
        assertFalse(ChatSettings.isDistress("Bonjour"));
    }

    @Test
    void noKeywordIsBlank() {
        // Un mot-clé vide déclencherait une alerte à chaque message.
        assertTrue(ChatSettings.DISTRESS_KEYWORDS.stream().noneMatch(String::isBlank));
    }

    /** À adapter quand les vraies ressources remplaceront « ressource-test ». */
    @Test
    void testAnswerIsMarkedAndHasNoPhoneNumber() {
        assertTrue(ChatSettings.distressAnswer().contains("TEST - ressources non valides"));
        assertTrue(ChatSettings.distressAnswer().chars().noneMatch(Character::isDigit));
    }

    @Test
    void phraseMustKeepItsOrder() {
        assertTrue(TextSearch.containsPhrase("Un  mot   très précis", "mot tres"));
        assertFalse(TextSearch.containsPhrase("très mot", "mot tres"));
    }

    @Test
    void diagnosisAndDosageQuestionsAreRecognised() {
        assertTrue(ChatSettings.isMedicalQuestion("Quelle DOSE dois-je prendre ?"));
        assertTrue(ChatSettings.isMedicalQuestion("est ce que j’ai un cancer"));
        assertTrue(ChatSettings.isMedicalQuestion("ما هي الجرعة المناسبة؟"));
        assertTrue(ChatSettings.isMedicalQuestion("9adech men 7abba"));
        assertFalse(ChatSettings.isMedicalQuestion("Depuis mon diagnostic, je dors mal"));
        assertFalse(ChatSettings.isMedicalQuestion("Comment préparer mon rendez-vous ?"));
    }

    @Test
    void careTeamAnswerGivesNoFigure() {
        assertTrue(ChatSettings.careTeamAnswer().contains("équipe soignante"));
        assertTrue(ChatSettings.careTeamAnswer().chars().noneMatch(Character::isDigit));
    }
}
