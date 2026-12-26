package tn.chifaa.api.service;

import java.util.Map;
import java.util.regex.Pattern;

/** Langue et sujet d'un message, par des règles simples : null quand on ne sait pas. */
public final class MessageTags {

    private static final Pattern ARABIC = Pattern.compile("\\p{IsArabic}");
    private static final Pattern LATIN = Pattern.compile("\\p{IsLatin}");
    /** Darija en lettres latines : un chiffre remplace une lettre arabe (7abit, n7eb, 3andi). */
    private static final Pattern DARIJA_DIGIT = Pattern.compile("(?<![\\p{L}\\d])\\p{L}*[379]\\p{L}{2,}");

    /**
     * Noms des sujets affichés dans l'app (topic_... de strings.xml).
     * PROVISOIRE : à remplacer par la liste officielle (Q-08), comme SheetTopic.java dans l'app.
     */
    private static final Map<String, String> TOPICS = Map.ofEntries(
            Map.entry("Rendez-vous", "TMP-APPOINTMENTS"),
            Map.entry("المواعيد", "TMP-APPOINTMENTS"),
            Map.entry("Vie quotidienne", "TMP-DAILY_LIFE"),
            Map.entry("الحياة اليومية", "TMP-DAILY_LIFE"),
            Map.entry("Émotions", "TMP-EMOTIONS"),
            Map.entry("المشاعر", "TMP-EMOTIONS"),
            Map.entry("Proches", "TMP-LOVED_ONES"),
            Map.entry("المقرّبون", "TMP-LOVED_ONES"),
            Map.entry("Droits et démarches", "TMP-RIGHTS"),
            Map.entry("الحقوق والإجراءات", "TMP-RIGHTS"),
            Map.entry("Fertilité", "TMP-FERTILITY"),
            Map.entry("الخصوبة", "TMP-FERTILITY"));

    private MessageTags() {
        // Classe utilitaire : pas d'instance.
    }

    /**
     * 'Darija', 'French', 'MSA', 'Mixed', ou null sans aucune lettre.
     *
     * @param preferredLanguage départage la darija et l'arabe standard, qui ont la même écriture
     */
    public static String language(String text, String preferredLanguage) {
        boolean arabic = ARABIC.matcher(text).find();
        boolean latin = LATIN.matcher(text).find();
        if (arabic && latin) {
            return "Mixed";
        }
        if (arabic) {
            return "Darija".equals(preferredLanguage) ? "Darija" : "MSA";
        }
        if (latin) {
            return DARIJA_DIGIT.matcher(text).find() ? "Darija" : "French";
        }
        return null;
    }

    /** Sujet dont le nom est dans le message ; null si aucun ou plusieurs. */
    public static String topic(String text) {
        var found = TOPICS.entrySet().stream()
                .filter(entry -> TextSearch.matches(entry.getKey(), text))
                .map(Map.Entry::getValue).distinct().toList();
        return found.size() == 1 ? found.get(0) : null;
    }
}
