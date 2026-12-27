package com.example.projet_chifaa.staff;

import android.widget.TextView;

import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.ui.Dates;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

/** Champ de date : un appui ouvre le calendrier. */
public final class DateField {

    private final Fragment fragment;
    private final TextView input;
    @StringRes
    private final int titleRes;
    private LocalDate date;

    public DateField(Fragment fragment, TextView input, @StringRes int titleRes, LocalDate date) {
        this.fragment = fragment;
        this.input = input;
        this.titleRes = titleRes;
        input.setOnClickListener(v -> open());
        set(date);
    }

    public LocalDate get() {
        return date;
    }

    private void set(LocalDate newDate) {
        date = newDate;
        input.setText(Dates.full(input.getContext(), newDate));
    }

    private void open() {
        String tag = "date_" + input.getId();
        if (fragment.getChildFragmentManager().findFragmentByTag(tag) != null) {
            return; // Déjà ouvert (double appui).
        }
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(titleRes)
                .setSelection(date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
                .build();
        picker.addOnPositiveButtonClickListener(millis ->
                set(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()));
        picker.show(fragment.getChildFragmentManager(), tag);
    }
}
