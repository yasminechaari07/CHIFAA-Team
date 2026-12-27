package com.example.projet_chifaa.staff.label;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/** Action menée (safety_events.action_taken). */
public enum EventAction implements ApiChoice {
    RESOURCE(R.string.action_resource, "Resource shared"),
    HUMAN(R.string.action_human, "Human contacted"),
    REFERRAL(R.string.action_referral, "Referral"),
    NONE(R.string.action_none, "None needed");

    @StringRes
    private final int labelRes;
    private final String apiCode;

    EventAction(@StringRes int labelRes, String apiCode) {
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
