package com.example.projet_chifaa.library;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/** Statut d'une fiche. Seul APPROVED est visible par les utilisatrices. */
public enum SheetStatus implements ApiChoice {
    DRAFT(R.string.sheet_status_draft, "Draft"),
    APPROVED(R.string.sheet_status_approved, "Clinically approved"),
    RETIRED(R.string.sheet_status_retired, "Retired");

    @StringRes
    private final int labelRes;
    private final String apiCode;

    SheetStatus(@StringRes int labelRes, String apiCode) {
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
