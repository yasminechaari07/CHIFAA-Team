package com.example.projet_chifaa.library;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.time.LocalDate;

/** Copies lisibles sans réseau. Fiches fictives. */
public class OfflineSheetsTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 6, 15);

    @Rule
    public final TemporaryFolder phone = new TemporaryFolder();
    private OfflineSheets copies;

    @Before
    public void setUp() {
        copies = new OfflineSheets(new File(phone.getRoot(), "sheets/compte-a"));
    }

    private static String json(String id, SheetTopic topic, String expiryDate) {
        return "{\"contentId\":\"" + id + "\",\"title\":\"Fiche fictive " + id + "\",\"topic\":\""
                + topic.getApiCode() + "\",\"language\":\"French\",\"contentText\":\"Texte é الخصوبة\","
                + "\"expiryDate\":" + (expiryDate == null ? "null" : "\"" + expiryDate + "\"") + "}";
    }

    @Test
    public void openedSheetIsReadAgainWithItsText() {
        assertTrue(copies.findAll(TODAY).isEmpty());
        copies.save("KB-0001", json("KB-0001", SheetTopic.EMOTIONS, null));
        assertEquals("Texte é الخصوبة", copies.find("KB-0001", TODAY).text);
        assertNull(copies.find("KB-0002", TODAY));
    }

    @Test
    public void expiredCopyIsHiddenAndDeleted() {
        copies.save("KB-0001", json("KB-0001", SheetTopic.EMOTIONS, "2026-06-15"));
        copies.save("KB-0002", json("KB-0002", SheetTopic.EMOTIONS, "2026-06-14"));
        assertEquals(1, copies.findAll(TODAY).size());
        assertNotNull(copies.find("KB-0001", TODAY)); // Dernier jour : encore visible.
        assertNull(copies.find("KB-0002", TODAY.minusYears(1))); // Vraiment supprimée.
    }

    @Test
    public void sheetNoLongerAvailableIsRemoved() {
        copies.save("KB-0001", json("KB-0001", SheetTopic.EMOTIONS, null));
        copies.remove("KB-0001");
        assertNull(copies.find("KB-0001", TODAY));
    }

    @Test
    public void copiesBelongToOneAccount() {
        copies.save("KB-0001", json("KB-0001", SheetTopic.EMOTIONS, null));
        OfflineSheets other = new OfflineSheets(new File(phone.getRoot(), "sheets/compte-b"));
        assertTrue(other.findAll(TODAY).isEmpty());
    }

    @Test
    public void searchAndFiltersWorkOffline() {
        copies.save("KB-0001", json("KB-0001", SheetTopic.EMOTIONS, null));
        copies.save("KB-0002", json("KB-0002", SheetTopic.FERTILITY, null));
        LibraryViewModel viewModel = new LibraryViewModel();
        assertEquals(2, viewModel.filterOffline(copies.findAll(TODAY)).size());
        viewModel.topic = SheetTopic.FERTILITY;
        assertEquals(1, viewModel.filterOffline(copies.findAll(TODAY)).size());
        viewModel.query = "TEXTE e";
        assertEquals(1, viewModel.filterOffline(copies.findAll(TODAY)).size());
        viewModel.query = "introuvable";
        assertEquals(0, viewModel.filterOffline(copies.findAll(TODAY)).size());
    }
}
