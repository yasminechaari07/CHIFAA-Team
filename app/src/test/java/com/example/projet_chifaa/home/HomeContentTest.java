package com.example.projet_chifaa.home;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.net.URI;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Contenu de l'accueil : liens des témoignages et message du jour. */
public class HomeContentTest {

    private static final List<String> SOURCES =
            Arrays.asList("www.fondation-arc.org", "curie.fr", "www.fondationaphp.fr");

    @Test
    public void eachStoryLinksToItsOwnPageOnTheOriginalSite() {
        Set<String> urls = new HashSet<>();
        for (Story story : Story.values()) {
            URI uri = URI.create(story.url);
            assertEquals(story.name(), "https", uri.getScheme());
            assertTrue(story.name(), SOURCES.contains(uri.getHost()));
            urls.add(story.url);
        }
        assertEquals(Story.values().length, urls.size());
    }

    @Test
    public void dailyMessageStaysTheSameAllDayAndChangesTheNextDay() {
        String[] messages = {"a", "b", "c"};
        LocalDate day = LocalDate.of(2026, 12, 31);
        assertEquals(DailyMessage.of(day, messages), DailyMessage.of(day, messages));
        assertNotEquals(DailyMessage.of(day, messages), DailyMessage.of(day.plusDays(1), messages));
        assertEquals(DailyMessage.of(day, messages), DailyMessage.of(day.plusDays(3), messages));
        // Une horloge mal réglée (avant 1970) ne fait pas planter l'accueil.
        assertEquals("c", DailyMessage.of(LocalDate.of(1969, 12, 31), messages));
    }
}
