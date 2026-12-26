package com.example.projet_chifaa.health;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/** Structure de prise en charge (valeurs du cahier des charges). */
public enum FacilityType implements ApiChoice {
    PUBLIC_HOSPITAL(R.string.facility_public_hospital, "Public hospital"),
    PRIVATE_CLINIC(R.string.facility_private_clinic, "Private clinic"),
    ABROAD(R.string.facility_abroad, "Abroad"),
    PREFER_NOT_TO_SAY(R.string.prefer_not_to_say, "Prefer not to say");

    @StringRes
    private final int labelRes;
    private final String apiCode;

    FacilityType(@StringRes int labelRes, String apiCode) {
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
