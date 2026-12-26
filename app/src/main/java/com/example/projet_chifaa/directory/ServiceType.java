package com.example.projet_chifaa.directory;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/**
 * Types de service. PROVISOIRE : codes de schema.sql, à remplacer par la liste
 * officielle du catalogue (AT-032).
 */
public enum ServiceType implements ApiChoice {
    ONCOLOGY(R.string.service_oncology, "oncologie"),
    PSYCHOLOGY(R.string.service_psychology, "psychologique"),
    LEGAL(R.string.service_legal, "juridique"),
    FERTILITY(R.string.service_fertility, "fertilité"),
    FINANCIAL(R.string.service_financial, "financier"),
    PEERS(R.string.service_peers, "pairs"),
    PROSTHESES(R.string.service_prostheses, "prothèses et perruques"),
    TRANSPORT(R.string.service_transport, "transport"),
    CNAM(R.string.service_cnam, "aide CNAM");

    @StringRes
    private final int labelRes;
    private final String apiCode;

    ServiceType(@StringRes int labelRes, String apiCode) {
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
