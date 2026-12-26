package tn.chifaa.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import tn.chifaa.api.entity.KbItem;

/** Choix d'une fiche. Titres et textes fictifs. */
class SheetSearchTest {

    private static final List<KbItem> SHEETS = List.of(
            sheet("A", "Préparer un voyage", "Notez vos questions. La tristesse passe parfois."),
            sheet("B", "Choisir un jardin", "Préparer la terre, puis semer des graines."),
            sheet("C", "اختيار الحديقة", "نص وهمي"));

    private static KbItem sheet(String id, String title, String text) {
        KbItem sheet = new KbItem();
        sheet.setContentId(id);
        sheet.setTitle(title);
        sheet.setContentText(text);
        return sheet;
    }

    private static String best(String message) {
        return SheetSearch.best(message, SHEETS).map(KbItem::getContentId).orElse(null);
    }

    @Test
    void titleCountsMoreThanText() {
        assertEquals("A", best("Comment PREPARER ?"));
        assertEquals("B", best("Quel jardin choisir ?"));
    }

    @Test
    void pluralsAndArabicArticlesAreIgnored() {
        assertEquals("B", best("les jardins"));
        assertEquals("C", best("حديقة"));
        assertEquals("A", best("triste"));
    }

    @Test
    void oneWordAmongManyIsNotEnough() {
        assertEquals(null, best("Préparer un gâteau au chocolat"));
        assertEquals(null, best("semer ailleurs"));
        assertEquals(null, best("Bonjour, merci"));
        assertEquals(null, best("?"));
    }
}
