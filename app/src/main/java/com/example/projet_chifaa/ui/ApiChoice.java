package com.example.projet_chifaa.ui;

import androidx.annotation.Nullable;

/** Valeur d'une liste fermée, avec le code enregistré dans la base. */
public interface ApiChoice extends Choice {

    /** null si la base n'a pas de valeur pour cette réponse : elle est enregistrée vide. */
    @Nullable
    String getApiCode();

    /** Réponse correspondant à une valeur de la base, ou null si elle est vide ou inconnue. */
    @Nullable
    static <T extends ApiChoice> T find(T[] values, @Nullable String apiCode) {
        for (T value : values) {
            if (apiCode != null && apiCode.equals(value.getApiCode())) {
                return value;
            }
        }
        return null;
    }
}
