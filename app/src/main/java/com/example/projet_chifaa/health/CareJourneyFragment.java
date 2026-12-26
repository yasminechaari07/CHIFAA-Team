package com.example.projet_chifaa.health;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.ApiErrors;
import com.example.projet_chifaa.api.ChifaaApi;
import com.example.projet_chifaa.session.DemoAccount;
import com.example.projet_chifaa.session.DemoSession;
import com.example.projet_chifaa.ui.ChoiceChips;
import com.example.projet_chifaa.ui.LeaveConfirmation;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import org.json.JSONException;
import org.json.JSONObject;

import java.time.Year;

/** « Mon parcours » : chaque question propose « Je préfère ne pas répondre ». */
public class CareJourneyFragment extends Fragment {

    /** Première année acceptée par le cahier des charges. */
    private static final int FIRST_YEAR = 1950;

    private CareJourneyViewModel viewModel;
    private LeaveConfirmation confirmBeforeLeaving;

    public CareJourneyFragment() {
        super(R.layout.fragment_care_journey);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        DemoAccount account = DemoSession.getAccount();
        if (account == null) {
            return; // L'activité est en train de revenir à l'écran de bienvenue.
        }
        viewModel = new ViewModelProvider(this).get(CareJourneyViewModel.class);
        confirmBeforeLeaving = LeaveConfirmation.attachTo(this);
        if (viewModel.getDraft() != null) {
            showForm(account, viewModel.getDraft()); // Après une rotation.
        } else {
            load(account);
        }
    }

    /** Le formulaire reste caché tant que les réponses enregistrées ne sont pas connues. */
    private void load(DemoAccount account) {
        View progress = requireView().findViewById(R.id.progress_journey);
        progress.setVisibility(View.VISIBLE);
        ChifaaApi.loadJourney(account.getAccessToken(), (json, error) -> {
            if (getView() == null) return;
            progress.setVisibility(View.GONE);
            if (error != null) {
                Snackbar.make(requireView(), ApiErrors.messageOf(error),
                                Snackbar.LENGTH_INDEFINITE)
                        .setAction(R.string.action_retry, v -> load(account)).show();
                return;
            }
            try {
                viewModel.load(CareJourney.fromJson(new JSONObject(json)));
            } catch (JSONException exception) { throw new IllegalStateException(exception); }
            showForm(account, viewModel.getDraft());
        });
    }

    private void showForm(DemoAccount account, CareJourney draft) {
        View view = requireView();
        view.findViewById(R.id.form_journey).setVisibility(View.VISIBLE);
        ChoiceChips.fill(view.findViewById(R.id.group_cancer_type), CancerType.values(),
                draft.cancerType, value -> {
                    draft.cancerType = value;
                    onChanged();
                });
        ChoiceChips.fill(view.findViewById(R.id.group_phase), CarePhase.values(),
                draft.phase, value -> {
                    draft.phase = value;
                    onChanged();
                });
        ChoiceChips.fill(view.findViewById(R.id.group_period), DiagnosisPeriod.values(),
                draft.diagnosisPeriod, value -> {
                    draft.diagnosisPeriod = value;
                    onChanged();
                });
        setUpYears(view.findViewById(R.id.input_year), draft);
        ChoiceChips.fillMultiple(view.findViewById(R.id.group_treatments), Treatment.values(),
                draft.treatments, Treatment.PREFER_NOT_TO_SAY, this::onChanged);
        ChoiceChips.fill(view.findViewById(R.id.group_facility), FacilityType.values(),
                draft.facility, value -> {
                    draft.facility = value;
                    onChanged();
                });

        view.findViewById(R.id.button_save_journey).setOnClickListener(
                v -> save(account, draft.copy()));
        onChanged();
    }

    private void save(DemoAccount account, CareJourney sent) {
        View button = requireView().findViewById(R.id.button_save_journey);
        button.setEnabled(false);
        JSONObject request;
        try {
            request = sent.toJson();
        } catch (JSONException exception) { throw new IllegalStateException(exception); }
        ChifaaApi.saveJourney(account.getAccessToken(), request, (json, error) -> {
            if (error == null) {
                viewModel.markSaved(sent);
            }
            if (getView() == null) return;
            button.setEnabled(true);
            onChanged();
            Snackbar.make(requireView(), error == null ? R.string.journey_saved
                    : ApiErrors.messageOf(error), Snackbar.LENGTH_LONG).show();
        });
    }

    /** « Je préfère ne pas répondre », puis les années de la plus récente à la plus ancienne. */
    private void setUpYears(MaterialAutoCompleteTextView input, CareJourney draft) {
        int currentYear = Year.now().getValue();
        String[] items = new String[currentYear - FIRST_YEAR + 2];
        items[0] = getString(R.string.prefer_not_to_say);
        for (int i = 1; i < items.length; i++) {
            items[i] = String.valueOf(currentYear - i + 1);
        }
        input.setSimpleItems(items);
        if (draft.diagnosisYear == CareJourney.YEAR_NOT_SAID) {
            input.setText(items[0], false);
        } else if (draft.diagnosisYear != CareJourney.NO_YEAR) {
            input.setText(String.valueOf(draft.diagnosisYear), false);
        }
        input.setOnItemClickListener((parent, item, position, id) -> {
            draft.diagnosisYear = position == 0
                    ? CareJourney.YEAR_NOT_SAID : currentYear - position + 1;
            onChanged();
        });
    }

    private void onChanged() {
        confirmBeforeLeaving.setEnabled(viewModel.hasUnsavedChanges());
    }
}
