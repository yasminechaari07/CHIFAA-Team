package com.example.projet_chifaa.library;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/** Langue dans laquelle une fiche est écrite. */
public enum SheetLanguage implements ApiChoice {
    FRENCH(R.string.preferred_french, "French"),
    STANDARD_ARABIC(R.string.preferred_standard_arabic, "MSA"),
    DARIJA(R.string.preferred_darija, "Darija");

    @StringRes
    private final int labelRes;
    private final String apiCode;

    SheetLanguage(@StringRes int labelRes, String apiCode) {
        this.labelRes = labelRes;
        this.apiCode = apiCode;
    }

    @Override
    public int getLabelRes() {
        return labelRes;
    }

    @Override
    public String getApiCode() {
        return apiCode;
    }
}
