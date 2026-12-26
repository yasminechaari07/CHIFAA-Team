package com.example.projet_chifaa.library;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/**
 * Sujet d'une fiche.
 *
 * <p>PROVISOIRE : la liste officielle reste à fixer (Q-08). Les codes « TMP-... » sont à
 * remplacer ici et dans les fiches de la base (data.sql du serveur).</p>
 */
public enum SheetTopic implements ApiChoice {
    APPOINTMENTS(R.string.topic_appointments, "TMP-APPOINTMENTS"),
    DAILY_LIFE(R.string.topic_daily_life, "TMP-DAILY_LIFE"),
    EMOTIONS(R.string.topic_emotions, "TMP-EMOTIONS"),
    LOVED_ONES(R.string.topic_loved_ones, "TMP-LOVED_ONES"),
    RIGHTS(R.string.topic_rights, "TMP-RIGHTS"),
    FERTILITY(R.string.topic_fertility, "TMP-FERTILITY");

    @StringRes
    private final int labelRes;
    private final String apiCode;

    SheetTopic(@StringRes int labelRes, String apiCode) {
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
