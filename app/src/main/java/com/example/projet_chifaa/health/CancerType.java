package com.example.projet_chifaa.health;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/** Type de cancer (valeurs du cahier des charges). */
public enum CancerType implements ApiChoice {
    BREAST(R.string.cancer_breast, "Breast"),
    CERVICAL(R.string.cancer_cervical, "Cervical"),
    OTHER(R.string.cancer_other, "Other"),
    PREFER_NOT_TO_SAY(R.string.prefer_not_to_say, "Prefer not to say");

    @StringRes
    private final int labelRes;
    private final String apiCode;

    CancerType(@StringRes int labelRes, String apiCode) {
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
