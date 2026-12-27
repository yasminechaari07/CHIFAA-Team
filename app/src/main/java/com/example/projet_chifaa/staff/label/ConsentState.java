package com.example.projet_chifaa.staff.label;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/** Statut d'un consentement (consents.consent_status). */
public enum ConsentState implements ApiChoice {
    GIVEN(R.string.consent_state_given, "Given"),
    WITHDRAWN(R.string.consent_state_withdrawn, "Withdrawn"),
    EXPIRED(R.string.consent_state_expired, "Expired");

    @StringRes
    private final int labelRes;
    private final String apiCode;

    ConsentState(@StringRes int labelRes, String apiCode) {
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
