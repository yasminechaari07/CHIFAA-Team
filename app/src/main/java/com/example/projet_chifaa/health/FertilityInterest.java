package com.example.projet_chifaa.health;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.Choice;

/** Souhait de recevoir des informations sur la fertilité. */
public enum FertilityInterest implements Choice {
    YES(R.string.fertility_yes, true),
    NO(R.string.fertility_no, false),
    PREFER_NOT_TO_SAY(R.string.prefer_not_to_say, null);

    @StringRes
    private final int labelRes;
    /** Valeur enregistrée dans la base ; null = enregistré vide. */
    @Nullable
    final Boolean apiValue;

    FertilityInterest(@StringRes int labelRes, @Nullable Boolean apiValue) {
        this.labelRes = labelRes;
        this.apiValue = apiValue;
    }

    /** Réponse relue dans la base ; null = sans réponse. */
    @Nullable
    static FertilityInterest of(@Nullable Boolean apiValue) {
        return apiValue == null ? null : apiValue ? YES : NO;
    }

    @Override
    public int getLabelRes() {
        return labelRes;
    }
}
