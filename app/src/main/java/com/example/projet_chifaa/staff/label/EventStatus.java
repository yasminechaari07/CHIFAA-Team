package com.example.projet_chifaa.staff.label;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/** Statut d'un événement (safety_events.event_status). */
public enum EventStatus implements ApiChoice {
    OPEN(R.string.event_open, "Open"),
    IN_PROGRESS(R.string.event_in_progress, "In progress"),
    RESOLVED(R.string.event_resolved, "Resolved"),
    CLOSED(R.string.event_closed, "Closed");

    @StringRes
    private final int labelRes;
    private final String apiCode;

    EventStatus(@StringRes int labelRes, String apiCode) {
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
