package com.example.projet_chifaa.staff.label;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/** Type de demande (data_requests.record_type). */
public enum RequestType implements ApiChoice {
    ACCESS(R.string.request_access, "Access request"),
    RECTIFICATION(R.string.request_rectification, "Rectification"),
    DELETION(R.string.request_deletion, "Deletion request"),
    WITHDRAWAL(R.string.request_withdrawal, "Consent withdrawal"),
    INCIDENT(R.string.request_incident, "Incident / breach");

    @StringRes
    private final int labelRes;
    private final String apiCode;

    RequestType(@StringRes int labelRes, String apiCode) {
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
