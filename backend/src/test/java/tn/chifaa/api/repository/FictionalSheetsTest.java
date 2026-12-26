package tn.chifaa.api.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Statement;

import org.junit.jupiter.api.Test;

/** Fiches fictives de data.sql. */
class FictionalSheetsTest extends FictionalDataTestBase {

    private int count(String condition) throws Exception {
        return Integer.parseInt(query("select count(*) from kb_items where " + condition));
    }

    @Test
    void everyStatusIsPresent() throws Exception {
        assertEquals(15, count("1 = 1"));
        assertEquals(12, count("approval_status = 'Clinically approved' and expiry_date > date('now')"));
        assertEquals(1, count("approval_status = 'Clinically approved' and expiry_date <= date('now')"));
        assertEquals(1, count("approval_status = 'Draft'"));
        assertEquals(1, count("approval_status = 'Retired'"));
    }

    @Test
    void everySheetIsMarkedAsFictional() throws Exception {
        assertEquals(0, count("is_fictional <> 1 or clinical_reviewer is not null"));
        assertEquals(0, count("language = 'French' and source_reference <> 'Contenu fictif \u2013 non validé'"));
    }

    @Test
    void restartingTheServerDoesNotDuplicateOrOverwrite() throws Exception {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("update kb_items set title = 'Titre modifié' where content_id = 'KB-0001'");
        }
        run("data.sql");
        assertEquals(15, count("1 = 1"));
        assertEquals("Titre modifié", query("select title from kb_items where content_id = 'KB-0001'"));
    }

    @Test
    void accentsAndParagraphsAreKept() throws Exception {
        assertEquals("Préparer son rendez-vous", query("select title from kb_items where content_id = 'KB-0001'"));
        assertTrue(query("select content_text from kb_items where content_id = 'KB-0001'").contains(".\n\nLe jour venu"));
    }
}
