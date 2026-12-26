package com.example.projet_chifaa.profile;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.Choice;

/** Langue dans laquelle l'utilisatrice préfère échanger. Différente de la langue de l'interface. */
public enum PreferredLanguage implements Choice {
    DARIJA(R.string.preferred_darija, "Darija"),
    FRENCH(R.string.preferred_french, "French"),
    STANDARD_ARABIC(R.string.preferred_standard_arabic, "MSA"),
    MIXED(R.string.preferred_mixed, "Mixed");

    @StringRes
    private final int labelRes;

    /** Valeur enregistrée dans la base (colonne users.preferred_language). */
    public final String apiCode;

    PreferredLanguage(@StringRes int labelRes, String apiCode) {
        this.apiCode = apiCode;
        this.labelRes = labelRes;
    }

    @Override
    public int getLabelRes() {
        return labelRes;
    }
}
