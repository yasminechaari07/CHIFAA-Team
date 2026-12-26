package com.example.projet_chifaa.library;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

/** Lecture des fiches envoyées par le serveur, et choix de la langue. Fiches fictives. */
public class LibraryTest {

    private static final String LIST = "[{\"contentId\":\"KB-0001\",\"title\":\"Émotions fictives\","
            + "\"topic\":\"" + SheetTopic.EMOTIONS.getApiCode() + "\",\"language\":\"French\",\"fictional\":true},"
            + "{\"contentId\":\"KB-0002\",\"title\":\"الخصوبة\",\"topic\":\"INCONNU\","
            + "\"language\":\"MSA\",\"fictional\":false}]";

    private final LibraryViewModel viewModel = new LibraryViewModel();

    @Test
    public void listIsReadWithItsCodes() throws Exception {
        List<Sheet> sheets = Sheet.listFromJson(LIST);
        assertEquals(2, sheets.size());
        assertEquals("KB-0001", sheets.get(0).id);
        assertEquals(SheetTopic.EMOTIONS, sheets.get(0).topic);
        assertEquals(SheetLanguage.FRENCH, sheets.get(0).language);
        assertTrue(sheets.get(0).fictional);
        assertNull(sheets.get(1).topic); // Sujet inconnu de l'app : pas d'erreur.
        assertFalse(sheets.get(1).fictional);
    }

    @Test
    public void detailIsReadEvenWithoutExpiryDateOrEvidence() throws Exception {
        String start = "{\"contentId\":\"KB-0001\",\"title\":\"Titre\",\"contentText\":\"Texte fictif\","
                + "\"sourceReference\":\"Source fictive\",\"reviewDate\":\"2026-01-05\",";
        Sheet full = Sheet.fromJson(start + "\"expiryDate\":\"2027-01-05\",\"evidenceLevel\":\"Expert opinion\"}");
        assertEquals("Texte fictif", full.text);
        assertEquals("Source fictive", full.source);
        assertEquals(LocalDate.of(2026, 1, 5), full.reviewDate);
        assertEquals(LocalDate.of(2027, 1, 5), full.expiryDate);
        assertEquals(EvidenceLevel.EXPERT_OPINION, full.evidence);
        assertTrue(full.fictional); // Marquage absent : fictive par prudence.

        Sheet partial = Sheet.fromJson(start + "\"expiryDate\":null,\"evidenceLevel\":null}");
        assertNull(partial.expiryDate);
        assertNull(partial.evidence);
    }

    @Test
    public void interfaceLanguageNeverReplacesTheUsersChoice() {
        viewModel.suggestLanguage(SheetLanguage.FRENCH);
        viewModel.suggestLanguage(SheetLanguage.STANDARD_ARABIC);
        assertEquals(SheetLanguage.STANDARD_ARABIC, viewModel.getLanguage());
        viewModel.chooseLanguage(null);
        viewModel.suggestLanguage(SheetLanguage.FRENCH);
        assertNull(viewModel.getLanguage());
    }
}
