package com.example.projet_chifaa.staff.label;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/** Raison d'un accès (access_log.purpose). */
public enum AccessPurpose implements ApiChoice {
    SAFETY(R.string.access_for_safety, "Safety follow-up"),
    SUPPORT(R.string.access_for_support, "Support"),
    ANALYSIS(R.string.access_for_analysis, "Analysis"),
    MAINTENANCE(R.string.access_for_maintenance, "Maintenance"),
    AUDIT(R.string.access_for_audit, "Audit"),
    OTHER(R.string.access_for_other, "Other");

    @StringRes
    private final int labelRes;
    private final String apiCode;

    AccessPurpose(@StringRes int labelRes, String apiCode) {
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
