package com.example.projet_chifaa.staff.label;

import android.content.Context;

import androidx.annotation.Nullable;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;
import com.example.projet_chifaa.ui.Dates;

import org.json.JSONObject;

import java.time.Instant;
import java.time.LocalDate;

/** Transforme les valeurs reçues du serveur en textes à afficher. */
public final class Labels {

    private Labels() {
        // Classe utilitaire : pas d'instance.
    }

    /** null si le champ est absent ou vide. */
    @Nullable
    public static String text(JSONObject json, String key) {
        String value = json.isNull(key) ? "" : json.optString(key).trim();
        return value.isEmpty() ? null : value;
    }

    /** Libellé traduit ; le code lui-même s'il est inconnu, « Non précisé » s'il est vide. */
    public static <T extends ApiChoice> String of(Context context, T[] values, @Nullable String code) {
        T value = ApiChoice.find(values, code);
        return value != null ? context.getString(value.getLabelRes()) : orNotSpecified(context, code);
    }

    public static String orNotSpecified(Context context, @Nullable String value) {
        return value == null ? context.getString(R.string.not_specified) : value;
    }

    /** « 2026-12-17 » devient « 17 décembre 2026 ». */
    public static String date(Context context, @Nullable String value) {
        return value == null ? context.getString(R.string.not_specified)
                : Dates.full(context, LocalDate.parse(value));
    }

    public static String dateTime(Context context, @Nullable String value) {
        return value == null ? context.getString(R.string.not_specified)
                : Dates.withTime(context, Instant.parse(value));
    }

    /** Exemples : « 45 min », « 3 h 20 min », « 2 j 5 h ». */
    public static String delay(Context context, long minutes) {
        if (minutes < 60) {
            return context.getString(R.string.delay_minutes, minutes);
        }
        long hours = minutes / 60;
        return hours < 24 ? context.getString(R.string.delay_hours, hours, minutes % 60)
                : context.getString(R.string.delay_days, hours / 24, hours % 24);
    }
}
