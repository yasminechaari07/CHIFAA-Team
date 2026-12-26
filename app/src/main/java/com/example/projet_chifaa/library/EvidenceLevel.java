package com.example.projet_chifaa.library;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/** Niveau de preuve (valeurs du cahier des charges). */
public enum EvidenceLevel implements ApiChoice {
    HIGH(R.string.evidence_high, "High"),
    MODERATE(R.string.evidence_moderate, "Moderate"),
    LOW(R.string.evidence_low, "Low"),
    EXPERT_OPINION(R.string.evidence_expert_opinion, "Expert opinion");

    @StringRes
    private final int labelRes;
    private final String apiCode;

    EvidenceLevel(@StringRes int labelRes, String apiCode) {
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
