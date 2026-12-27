package com.example.projet_chifaa.staff.label;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/** Gravité, de la plus forte à la plus faible (safety_events.severity). */
public enum EventSeverity implements ApiChoice {
    CRITICAL(R.string.severity_critical, "Critical"),
    HIGH(R.string.severity_high, "High"),
    MEDIUM(R.string.severity_medium, "Medium"),
    LOW(R.string.severity_low, "Low");

    @StringRes
    private final int labelRes;
    private final String apiCode;

    EventSeverity(@StringRes int labelRes, String apiCode) {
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
