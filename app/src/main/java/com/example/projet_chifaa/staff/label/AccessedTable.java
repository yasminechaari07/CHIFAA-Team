package com.example.projet_chifaa.staff.label;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/** Données consultées (access_log.table_name). */
public enum AccessedTable implements ApiChoice {
    IDENTITIES(R.string.staff_tab_identities, "identities"),
    CONSENTS(R.string.staff_tab_consents, "consents"),
    REQUESTS(R.string.staff_tab_requests, "data_requests"),
    STATISTICS(R.string.statistics_title, "statistics"),
    ACCOUNTS(R.string.access_accounts, "users"),
    SAFETY_EVENTS(R.string.staff_tab_events, "safety_events");

    @StringRes
    private final int labelRes;
    private final String apiCode;

    AccessedTable(@StringRes int labelRes, String apiCode) {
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
