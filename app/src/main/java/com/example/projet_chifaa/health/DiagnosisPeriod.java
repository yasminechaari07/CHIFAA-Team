package com.example.projet_chifaa.health;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/** Ancienneté du diagnostic (valeurs du cahier des charges). */
public enum DiagnosisPeriod implements ApiChoice {
    UNDER_1_YEAR(R.string.period_under_1_year, "<1 yr"),
    FROM_1_TO_2_YEARS(R.string.period_from_1_to_2_years, "1\u20132 yrs"),
    FROM_3_TO_5_YEARS(R.string.period_from_3_to_5_years, "3\u20135 yrs"),
    OVER_5_YEARS(R.string.period_over_5_years, ">5 yrs"),
    PREFER_NOT_TO_SAY(R.string.prefer_not_to_say, null);

    @StringRes
    private final int labelRes;
    private final String apiCode;

    DiagnosisPeriod(@StringRes int labelRes, String apiCode) {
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
