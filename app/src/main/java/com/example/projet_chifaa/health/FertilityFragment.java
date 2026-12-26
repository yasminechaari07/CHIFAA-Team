package com.example.projet_chifaa.health;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.ApiErrors;
import com.example.projet_chifaa.api.ChifaaApi;
import com.example.projet_chifaa.library.Sheet;
import com.example.projet_chifaa.library.SheetCards;
import com.example.projet_chifaa.library.SheetTopic;
import com.example.projet_chifaa.session.DemoAccount;
import com.example.projet_chifaa.session.DemoSession;
import com.example.projet_chifaa.ui.ChoiceChips;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONException;
import org.json.JSONObject;

/** Fertilité : les fiches ne sont proposées que si l'utilisatrice le souhaite. */
public class FertilityFragment extends Fragment {

    /** Dernière réponse choisie sur cet écran. */
    @Nullable
    private FertilityInterest answer;

    public FertilityFragment() {
        super(R.layout.fragment_fertility);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        DemoAccount account = DemoSession.getAccount();
        if (account == null) {
            return; // L'activité est en train de revenir à l'écran de bienvenue.
        }
        load(account);
    }

    /** Les réponses possibles n'apparaissent qu'une fois le choix enregistré connu. */
    private void load(DemoAccount account) {
        View progress = requireView().findViewById(R.id.progress_fertility);
        progress.setVisibility(View.VISIBLE);
        ChifaaApi.loadFertility(account.getAccessToken(), (json, error) -> {
            if (getView() == null) return;
            progress.setVisibility(View.GONE);
            if (error != null) {
                Snackbar.make(requireView(), ApiErrors.messageOf(error),
                                Snackbar.LENGTH_INDEFINITE)
                        .setAction(R.string.action_retry, v -> load(account)).show();
                return;
            }
            try {
                JSONObject response = new JSONObject(json);
                answer = FertilityInterest.of(response.isNull("interested")
                        ? null : response.getBoolean("interested"));
            } catch (JSONException exception) { throw new IllegalStateException(exception); }
            // Une seule question : la réponse est enregistrée tout de suite, sans bouton.
            ChoiceChips.fill(requireView().findViewById(R.id.group_fertility),
                    FertilityInterest.values(), answer, value -> {
                        answer = value;
                        showAnswer(value);
                        save(account);
                    });
            showAnswer(answer);
        });
    }

    private void save(DemoAccount account) {
        if (answer == null) return;
        ChifaaApi.saveFertility(account.getAccessToken(), answer.apiValue, (json, error) -> {
            if (getView() == null || error == null) return;
            // « Réessayer » envoie la dernière réponse choisie.
            Snackbar.make(requireView(), ApiErrors.messageOf(error), Snackbar.LENGTH_INDEFINITE)
                    .setAction(R.string.action_retry, v -> save(account)).show();
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        if (answer == FertilityInterest.YES) {
            loadSheets(); // Une fiche a pu être ouverte entre-temps.
        }
    }

    /** Fiches de la bibliothèque sur ce sujet, dans la langue de l'interface. */
    private void loadSheets() {
        DemoAccount account = DemoSession.getAccount();
        if (account == null) return;
        ChifaaApi.loadSheets(account.getAccessToken(), SheetTopic.FERTILITY.getApiCode(),
                SheetCards.interfaceLanguage(requireContext()).getApiCode(), null, (json, error) -> {
            if (getView() == null) return;
            if (error != null) {
                Snackbar.make(requireView(), ApiErrors.messageOf(error),
                                Snackbar.LENGTH_INDEFINITE)
                        .setAction(R.string.action_retry, v -> loadSheets()).show();
                return;
            }
            try {
                SheetCards.show(requireView().findViewById(R.id.list_sheets),
                        Sheet.listFromJson(json));
            } catch (JSONException exception) { throw new IllegalStateException(exception); }
        });
    }

    private void showAnswer(@Nullable FertilityInterest answer) {
        View view = requireView();
        boolean wanted = answer == FertilityInterest.YES;
        view.findViewById(R.id.fertility_sheets).setVisibility(wanted ? View.VISIBLE : View.GONE);
        view.findViewById(R.id.text_fertility_respected).setVisibility(
                answer != null && !wanted ? View.VISIBLE : View.GONE);
        if (wanted) {
            loadSheets();
        }
    }
}
