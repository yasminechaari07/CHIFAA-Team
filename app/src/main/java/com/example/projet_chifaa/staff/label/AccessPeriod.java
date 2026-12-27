package com.example.projet_chifaa.staff.label;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.Choice;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/** Période affichée dans le journal d'accès. */
public enum AccessPeriod implements Choice {
    DAY(R.string.period_day, 1),
    WEEK(R.string.period_week, 7),
    MONTH(R.string.period_month, 30);

    @StringRes
    private final int labelRes;
    private final int days;

    AccessPeriod(@StringRes int labelRes, int days) {
        this.labelRes = labelRes;
        this.days = days;
    }

    @Override
    public int getLabelRes() {
        return labelRes;
    }

    public Instant start(Instant now) {
        return now.minus(Duration.ofDays(days)).truncatedTo(ChronoUnit.SECONDS);
    }
}
