package com.example.projet_chifaa.staff.label;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/** Moyen de vérification d'un service (organisations.verification_method). */
public enum VerificationMethod implements ApiChoice {
    PHONE(R.string.verification_phone, "Phone call"),
    VISIT(R.string.verification_visit, "Site visit"),
    PARTNER(R.string.verification_partner, "Partner confirmation");

    @StringRes
    private final int labelRes;
    private final String apiCode;

    VerificationMethod(@StringRes int labelRes, String apiCode) {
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
