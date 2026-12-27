package com.example.projet_chifaa.staff.label;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/** Déclencheur (safety_events.trigger_type). PROVISOIRE : 7 valeurs à venir (AT-022). */
public enum EventTrigger implements ApiChoice {
    DISTRESS(R.string.trigger_distress, "Distress keyword");

    @StringRes
    private final int labelRes;
    private final String apiCode;

    EventTrigger(@StringRes int labelRes, String apiCode) {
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
