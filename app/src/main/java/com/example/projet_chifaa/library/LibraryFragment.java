package com.example.projet_chifaa.library;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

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
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONException;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/** M4 : fiches approuvées, avec recherche et filtres par sujet et par langue. */
public class LibraryFragment extends Fragment {

    /** Pause dans la saisie avant d'interroger le serveur. */
    private static final int TYPING_PAUSE_MS = 300;

    private final Runnable search = this::load;
    private LibraryViewModel viewModel;

    public LibraryFragment() {
        super(R.layout.fragment_library);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(LibraryViewModel.class);
        viewModel.suggestLanguage(SheetCards.interfaceLanguage(requireContext()));

        EditText searchInput = view.findViewById(R.id.input_search);
        searchInput.setText(viewModel.query);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                viewModel.query = s.toString();
                searchInput.removeCallbacks(search);
                searchInput.postDelayed(search, TYPING_PAUSE_MS);
            }
        });
        showFilters();
        view.findViewById(R.id.button_clear_filters).setOnClickListener(v -> {
            viewModel.clear();
            showFilters();
            searchInput.setText("");
            searchInput.removeCallbacks(search);
            load();
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        load();
    }

    /** Demande au serveur les fiches de la recherche et des filtres choisis. */
    private void load() {
        DemoAccount account = DemoSession.getAccount();
        if (getView() == null || account == null) {
            return; // L'activité est en train de revenir à l'écran de bienvenue.
        }
        View progress = requireView().findViewById(R.id.progress_library);
        progress.setVisibility(View.VISIBLE);
        SheetTopic topic = viewModel.topic;
        SheetLanguage language = viewModel.getLanguage();
        String query = viewModel.query;
        ChifaaApi.loadSheets(account.getAccessToken(), topic == null ? null : topic.getApiCode(),
                language == null ? null : language.getApiCode(), query, (json, error) -> {
            if (getView() == null || topic != viewModel.topic
                    || language != viewModel.getLanguage()
                    || !query.equals(viewModel.query)) {
                return; // Écran fermé, ou demande changée : une autre réponse va arriver.
            }
            progress.setVisibility(View.GONE);
            if (error != null) {
                // Serveur injoignable : on montre les fiches déjà ouvertes sur ce téléphone.
                viewModel.sheets = ChifaaApi.isOffline(error)
                        ? viewModel.filterOffline(OfflineSheets.of(requireContext(), account)
                                .findAll(LocalDate.now()))
                        : Collections.emptyList();
                boolean copies = !viewModel.sheets.isEmpty();
                showResults();
                if (!copies) {
                    // Ce n'est pas « aucune fiche » : on ne sait pas.
                    ((TextView) requireView().findViewById(R.id.text_result_count))
                            .setText(ApiErrors.messageOf(error));
                }
                Snackbar.make(requireView(), copies
                                ? R.string.offline_copies : ApiErrors.messageOf(error),
                                Snackbar.LENGTH_INDEFINITE)
                        .setAction(R.string.action_retry, v -> load()).show();
                return;
            }
            try {
                viewModel.sheets = Sheet.listFromJson(json);
            } catch (JSONException exception) { throw new IllegalStateException(exception); }
            showResults();
        });
    }

    private void showFilters() {
        View view = requireView();
        ChoiceChips.fillFilter(view.findViewById(R.id.group_topic), R.string.filter_all_topics,
                SheetTopic.values(), viewModel.topic, topic -> {
                    viewModel.topic = topic;
                    load();
                });
        ChoiceChips.fillFilter(view.findViewById(R.id.group_language),
                R.string.filter_all_languages, SheetLanguage.values(), viewModel.getLanguage(),
                language -> {
                    viewModel.chooseLanguage(language);
                    load();
                });
    }

    private void showResults() {
        View view = requireView();
        List<Sheet> sheets = viewModel.sheets;
        SheetCards.show(view.findViewById(R.id.list_sheets), sheets);

        boolean empty = sheets.isEmpty();
        view.findViewById(R.id.button_clear_filters)
                .setVisibility(empty ? View.VISIBLE : View.GONE);
        ((TextView) view.findViewById(R.id.text_result_count)).setText(empty
                ? getString(R.string.library_empty)
                : getResources().getQuantityString(
                        R.plurals.sheet_count, sheets.size(), sheets.size()));
    }
}
