package com.example.projet_chifaa.health;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/**
 * Étape du parcours.
 *
 * <p>PROVISOIRE : les codes « TMP-... » sont à remplacer ici, et seulement ici, par les
 * 7 valeurs du catalogue (AT-007). Le préfixe permet de retrouver dans la base les lignes
 * enregistrées avant ce remplacement.</p>
 */
public enum CarePhase implements ApiChoice {
    DIAGNOSIS(R.string.phase_diagnosis, "TMP-DIAGNOSIS"),
    WAITING_TREATMENT(R.string.phase_waiting_treatment, "TMP-WAITING_TREATMENT"),
    IN_TREATMENT(R.string.phase_in_treatment, "TMP-IN_TREATMENT"),
    BETWEEN_TREATMENTS(R.string.phase_between_treatments, "TMP-BETWEEN_TREATMENTS"),
    FOLLOW_UP(R.string.phase_follow_up, "TMP-FOLLOW_UP"),
    SURVIVORSHIP(R.string.phase_survivorship, "TMP-SURVIVORSHIP"),
    RECURRENCE(R.string.phase_recurrence, "TMP-RECURRENCE"),
    PREFER_NOT_TO_SAY(R.string.prefer_not_to_say, null);

    @StringRes
    private final int labelRes;
    private final String apiCode;

    CarePhase(@StringRes int labelRes, String apiCode) {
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
