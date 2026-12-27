package com.example.projet_chifaa.staff.label;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/** Finalité d'un consentement (consents.consent_purpose). */
public enum ConsentPurpose implements ApiChoice {
    SERVICE(R.string.purpose_service, "Service use"),
    HEALTH(R.string.purpose_health, "Health data"),
    AI_TRAINING(R.string.purpose_ai_training, "AI training reuse"),
    INTERVIEW(R.string.purpose_interview, "Research interview"),
    SURVEY(R.string.purpose_survey, "Survey"),
    USABILITY(R.string.purpose_usability, "Usability test"),
    RECORDING(R.string.purpose_recording, "Recording");

    @StringRes
    private final int labelRes;
    private final String apiCode;

    ConsentPurpose(@StringRes int labelRes, String apiCode) {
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
