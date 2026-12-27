package com.example.projet_chifaa.home;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;

/** Idées de bien-être de l'accueil. Aucun conseil médical ici. */
enum SelfCareTip {
    EMOTIONS(R.drawable.ic_heart, R.string.self_care_emotions_title,
            R.string.self_care_emotions_text),
    CONFIDENCE(R.drawable.ic_star, R.string.self_care_confidence_title,
            R.string.self_care_confidence_text),
    REST(R.drawable.ic_leaf, R.string.self_care_rest_title, R.string.self_care_rest_text),
    HELP(R.drawable.ic_chat, R.string.self_care_help_title, R.string.self_care_help_text);

    @DrawableRes
    final int iconRes;
    @StringRes
    final int titleRes;
    @StringRes
    final int textRes;

    SelfCareTip(@DrawableRes int iconRes, @StringRes int titleRes, @StringRes int textRes) {
        this.iconRes = iconRes;
        this.titleRes = titleRes;
        this.textRes = textRes;
    }
}
