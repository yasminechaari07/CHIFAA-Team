package com.example.projet_chifaa.ui;

import android.content.Context;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;

/** Affiche les dates dans la langue de l'application. */
public final class Dates {

    private Dates() {
        // Classe utilitaire : pas d'instance.
    }

    /** Exemple : « 17 décembre 2026 ». */
    public static String full(Context context, LocalDate date) {
        return date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)
                .withLocale(locale(context)));
    }

    /** Date et heure du téléphone. Exemple : « 17 déc. 2026, 14:05 ». */
    public static String withTime(Context context, Instant instant) {
        return DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
                .withLocale(locale(context)).format(instant.atZone(ZoneId.systemDefault()));
    }

    /** Exemple : « 17/12 ». */
    public static String dayAndMonth(Context context, LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("dd/MM", locale(context)));
    }

    private static Locale locale(Context context) {
        return context.getResources().getConfiguration().getLocales().get(0);
    }
}
