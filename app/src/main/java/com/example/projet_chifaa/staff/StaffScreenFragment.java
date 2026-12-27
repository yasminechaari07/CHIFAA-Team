package com.example.projet_chifaa.staff;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.ChifaaApi;
import com.example.projet_chifaa.api.StaffApi;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONException;

/** Outils communs aux écrans du back-office : chargement, envoi, erreurs et confirmation. */
public abstract class StaffScreenFragment extends Fragment {

    private static final String ARG_ITEM = "item";

    /** Une demande au serveur, lancée avec son callback. */
    protected interface Request {
        void start(ChifaaApi.Callback callback);
    }

    /** Traitement d'une réponse JSON. */
    protected interface Answer {
        void show(String json) throws JSONException;
    }

    protected StaffScreenFragment(@LayoutRes int layout) {
        super(layout);
    }

    /** Donne au fragment l'élément à ouvrir. */
    protected static <F extends Fragment> F forItem(F fragment, @Nullable String item) {
        Bundle args = new Bundle();
        args.putString(ARG_ITEM, item);
        fragment.setArguments(args);
        return fragment;
    }

    /** null pour un nouvel élément. */
    @Nullable
    protected String item() {
        return getArguments() == null ? null : getArguments().getString(ARG_ITEM);
    }

    protected StaffActivity staffActivity() {
        return (StaffActivity) requireActivity();
    }

    /** Charge des données ; en cas d'échec, propose de réessayer. */
    protected void load(String path, Answer answer) {
        showProgress(true);
        StaffApi.get(path, (json, error) -> {
            if (getView() == null) {
                return; // Écran fermé entre-temps.
            }
            showProgress(false);
            if (error != null) {
                Snackbar.make(requireView(), StaffApi.messageOf(error), Snackbar.LENGTH_INDEFINITE)
                        .setAction(R.string.action_retry, v -> load(path, answer)).show();
                return;
            }
            read(json, answer);
        });
    }

    /** Envoie une modification ; le bouton est bloqué pendant l'envoi. */
    protected void send(@Nullable View button, Request request, Answer answer) {
        if (button != null) {
            button.setEnabled(false);
        }
        showProgress(true);
        request.start((json, error) -> {
            if (getView() == null) {
                return;
            }
            showProgress(false);
            if (button != null) {
                button.setEnabled(true);
            }
            if (error != null) {
                Snackbar.make(requireView(), StaffApi.messageOf(error), Snackbar.LENGTH_LONG).show();
                return;
            }
            read(json, answer);
        });
    }

    private static void read(String json, Answer answer) {
        try {
            answer.show(json);
        } catch (JSONException exception) { throw new IllegalStateException(exception); }
    }

    /** Message de réussite, puis retour à la liste. */
    protected void finishWith(@StringRes int message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
        staffActivity().closeScreens();
    }

    protected void confirm(@StringRes int question, @StringRes int details, Runnable action) {
        confirm(question, getString(details), action);
    }

    protected void confirm(@StringRes int question, String details, Runnable action) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(question)
                .setMessage(details)
                .setPositiveButton(R.string.action_confirm, (dialog, which) -> action.run())
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    /** Ajoute une information : son nom, puis sa valeur. */
    protected static void addDetail(ViewGroup list, @StringRes int label, String value) {
        View detail = LayoutInflater.from(list.getContext()).inflate(R.layout.item_detail, list, false);
        ((TextView) detail.findViewById(R.id.text_label)).setText(label);
        ((TextView) detail.findViewById(R.id.text_value)).setText(value);
        list.addView(detail);
    }

    private void showProgress(boolean visible) {
        requireView().findViewById(R.id.progress_staff)
                .setVisibility(visible ? View.VISIBLE : View.INVISIBLE);
    }
}
