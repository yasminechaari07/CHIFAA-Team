package com.example.projet_chifaa.staff;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.Choice;
import com.example.projet_chifaa.ui.ChoiceChips;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Liste du back-office : chargement, filtre et cartes. Chaque liste indique seulement
 * son adresse sur le serveur et le contenu de ses cartes.
 */
public abstract class StaffListFragment extends StaffScreenFragment {

    @StringRes
    private final int titleRes;
    private List<JSONObject> items = new ArrayList<>();
    private boolean loaded;
    /** null = tout afficher. */
    @Nullable
    private Choice filter;

    protected StaffListFragment(@StringRes int titleRes) {
        super(R.layout.fragment_staff_list);
        this.titleRes = titleRes;
    }

    /** Adresse après « /api/staff ». */
    protected abstract String path();

    protected abstract void bind(JSONObject item, StaffCard card) throws JSONException;

    /** Pastilles de filtre ; aucune par défaut. */
    protected Choice[] filters() {
        return new Choice[0];
    }

    protected boolean matches(JSONObject item, Choice filter) {
        return true;
    }

    /** Dernier réglage avant l'affichage : garder une partie des éléments, ou les trier. */
    protected List<JSONObject> arrange(List<JSONObject> items) {
        return items;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ((TextView) view.findViewById(R.id.text_list_title)).setText(titleRes);
        if (filters().length > 0) {
            view.findViewById(R.id.scroll_filter).setVisibility(View.VISIBLE);
            ChoiceChips.fillFilter(view.findViewById(R.id.group_filter), R.string.filter_all_topics,
                    filters(), filter, choice -> {
                        filter = choice;
                        render();
                    });
        }
    }

    /** À chaque retour sur la liste : les données ont pu changer. */
    @Override
    public void onStart() {
        super.onStart();
        load();
    }

    protected void load() {
        load(path(), json -> {
            JSONArray array = new JSONArray(json);
            items = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                items.add(array.getJSONObject(i));
            }
            loaded = true;
            render();
        });
    }

    protected void render() {
        if (!loaded) {
            return; // Rien à dire tant que le serveur n'a pas répondu.
        }
        List<JSONObject> visible = new ArrayList<>();
        for (JSONObject item : arrange(items)) {
            if (filter == null || matches(item, filter)) {
                visible.add(item);
            }
        }
        ViewGroup list = requireView().findViewById(R.id.list_staff);
        list.removeAllViews();
        try {
            for (JSONObject item : visible) {
                bind(item, new StaffCard(list));
            }
        } catch (JSONException exception) { throw new IllegalStateException(exception); }
        ((TextView) requireView().findViewById(R.id.text_list_count)).setText(visible.isEmpty()
                ? getString(R.string.staff_list_empty)
                : getResources().getQuantityString(R.plurals.staff_count, visible.size(), visible.size()));
    }

    /** Bouton « Ajouter » en haut de la liste. */
    protected void showAddButton(@StringRes int label, Runnable action) {
        Button button = requireView().findViewById(R.id.button_add);
        button.setText(label);
        button.setVisibility(View.VISIBLE);
        button.setOnClickListener(v -> action.run());
    }
}
