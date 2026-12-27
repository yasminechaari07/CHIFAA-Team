package com.example.projet_chifaa.staff;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.IdRes;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;

/** Carte d'une liste du back-office. Une ligne sans texte est masquée. */
public final class StaffCard {

    private final View view;

    public StaffCard(ViewGroup list) {
        view = LayoutInflater.from(list.getContext()).inflate(R.layout.item_staff, list, false);
        view.setClickable(false);
        view.setFocusable(false);
        list.addView(view);
    }

    public StaffCard title(@Nullable String text) {
        return set(R.id.text_staff_title, text);
    }

    public StaffCard info(@Nullable String text) {
        return set(R.id.text_staff_info, text);
    }

    /** Statut, dans la couleur du rôle. */
    public StaffCard status(@Nullable String text) {
        return set(R.id.text_staff_status, text);
    }

    /** Alerte, en rouge. */
    public StaffCard alert(@Nullable String text) {
        return set(R.id.text_staff_alert, text);
    }

    public StaffCard onTap(Runnable action) {
        view.setClickable(true);
        view.setFocusable(true);
        view.setOnClickListener(v -> action.run());
        return this;
    }

    public StaffCard button(@StringRes int label, Runnable action) {
        Button button = view.findViewById(R.id.button_staff_action);
        button.setText(label);
        button.setVisibility(View.VISIBLE);
        button.setOnClickListener(v -> action.run());
        return this;
    }

    /** Bouton « Modifier », à côté de l'autre bouton. */
    public StaffCard editButton(Runnable action) {
        View button = view.findViewById(R.id.button_staff_edit);
        button.setVisibility(View.VISIBLE);
        button.setOnClickListener(v -> action.run());
        return this;
    }

    private StaffCard set(@IdRes int id, @Nullable String text) {
        TextView field = view.findViewById(id);
        field.setText(text);
        field.setVisibility(text == null ? View.GONE : View.VISIBLE);
        return this;
    }
}
