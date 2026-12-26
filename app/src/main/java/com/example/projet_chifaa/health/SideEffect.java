package com.example.projet_chifaa.health;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/**
 * Effets secondaires.
 *
 * <p>PROVISOIRE : les codes « TMP-... » sont à remplacer ici, et seulement ici, par les
 * 11 valeurs du catalogue (AT-073). Le préfixe permet de retrouver dans la base les lignes
 * enregistrées avant ce remplacement.</p>
 */
public enum SideEffect implements ApiChoice {
    FATIGUE(R.string.effect_fatigue, "TMP-FATIGUE"),
    PAIN(R.string.effect_pain, "TMP-PAIN"),
    NAUSEA(R.string.effect_nausea, "TMP-NAUSEA"),
    APPETITE_LOSS(R.string.effect_appetite_loss, "TMP-APPETITE_LOSS"),
    HAIR_LOSS(R.string.effect_hair_loss, "TMP-HAIR_LOSS"),
    HOT_FLASHES(R.string.effect_hot_flashes, "TMP-HOT_FLASHES"),
    SLEEP_TROUBLE(R.string.effect_sleep_trouble, "TMP-SLEEP_TROUBLE"),
    LOW_MOOD(R.string.effect_low_mood, "TMP-LOW_MOOD"),
    ARM_SWELLING(R.string.effect_arm_swelling, "TMP-ARM_SWELLING"),
    SKIN_CHANGES(R.string.effect_skin_changes, "TMP-SKIN_CHANGES"),
    NUMBNESS(R.string.effect_numbness, "TMP-NUMBNESS");

    @StringRes
    private final int labelRes;
    private final String apiCode;

    SideEffect(@StringRes int labelRes, String apiCode) {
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
