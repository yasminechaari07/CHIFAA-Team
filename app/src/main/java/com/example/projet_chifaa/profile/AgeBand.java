package com.example.projet_chifaa.profile;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.Choice;

/** Tranches d'âge du catalogue. L'âge exact n'est jamais demandé. */
public enum AgeBand implements Choice {
    FROM_18_TO_29(R.string.age_band_18_29, "18\u201329"),
    FROM_30_TO_39(R.string.age_band_30_39, "30\u201339"),
    FROM_40_TO_49(R.string.age_band_40_49, "40\u201349"),
    FROM_50_TO_59(R.string.age_band_50_59, "50\u201359"),
    FROM_60(R.string.age_band_60, "60+");

    @StringRes
    private final int labelRes;

    /** Valeur enregistrée dans la base (colonne users.age_band). */
    public final String apiCode;

    AgeBand(@StringRes int labelRes, String apiCode) {
        this.apiCode = apiCode;
        this.labelRes = labelRes;
    }

    @Override
    public int getLabelRes() {
        return labelRes;
    }
}
