package com.example.projet_chifaa.directory;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/** Coût d'un service (colonne organisations.cost). */
public enum ServiceCost implements ApiChoice {
    FREE(R.string.cost_free, "Free"),
    COVERED(R.string.cost_covered, "Covered by CNAM"),
    PAID(R.string.cost_paid, "Paid"),
    UNKNOWN(R.string.not_specified, "Unknown");

    @StringRes
    private final int labelRes;
    private final String apiCode;

    ServiceCost(@StringRes int labelRes, String apiCode) {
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
