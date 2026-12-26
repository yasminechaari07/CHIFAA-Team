package com.example.projet_chifaa.health;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/** Traitements, plusieurs réponses possibles (valeurs du cahier des charges). */
public enum Treatment implements ApiChoice {
    SURGERY(R.string.treatment_surgery, "Surgery"),
    RECONSTRUCTION(R.string.treatment_reconstruction, "Reconstruction"),
    CHEMOTHERAPY(R.string.treatment_chemotherapy, "Chemotherapy"),
    RADIOTHERAPY(R.string.treatment_radiotherapy, "Radiotherapy"),
    HORMONE_THERAPY(R.string.treatment_hormone_therapy, "Hormone therapy"),
    TARGETED_THERAPY(R.string.treatment_targeted_therapy, "Targeted therapy"),
    IMMUNOTHERAPY(R.string.treatment_immunotherapy, "Immunotherapy"),
    PREFER_NOT_TO_SAY(R.string.prefer_not_to_say, "Prefer not to say");

    @StringRes
    private final int labelRes;
    private final String apiCode;

    Treatment(@StringRes int labelRes, String apiCode) {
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
