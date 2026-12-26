package com.example.projet_chifaa.directory;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.ApiErrors;
import com.example.projet_chifaa.api.ChifaaApi;
import com.example.projet_chifaa.navigation.Destination;
import com.example.projet_chifaa.navigation.DetailActivity;
import com.example.projet_chifaa.profile.Governorate;
import com.example.projet_chifaa.session.DemoAccount;
import com.example.projet_chifaa.session.DemoSession;
import com.example.projet_chifaa.ui.ChoiceChips;
import com.example.projet_chifaa.ui.Dates;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import org.json.JSONException;

import java.util.Collections;
import java.util.List;

/** M6 : services de l'annuaire, avec un filtre par gouvernorat et un par type. */
public class DirectoryFragment extends Fragment {

    private DirectoryViewModel viewModel;

    public DirectoryFragment() {
        super(R.layout.fragment_directory);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(DirectoryViewModel.class);
        showFilters();
        view.findViewById(R.id.button_all_services).setOnClickListener(v -> {
            viewModel.governorate = null;
            viewModel.type = null;
            showFilters();
            load();
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        load();
    }

    private void showFilters() {
        View view = requireView();
        Governorate[] governorates = Governorate.values();
        // Première ligne : tous les gouvernorats.
        String[] labels = new String[governorates.length + 1];
        labels[0] = getString(R.string.filter_all_governorates);
        for (int i = 0; i < governorates.length; i++) {
            labels[i + 1] = getString(governorates[i].getLabelRes());
        }
        MaterialAutoCompleteTextView input = view.findViewById(R.id.input_filter_governorate);
        input.setSimpleItems(labels);
        input.setText(labels[viewModel.governorate == null ? 0
                : viewModel.governorate.ordinal() + 1], false);
        input.setOnItemClickListener((parent, item, position, id) -> {
            viewModel.governorate = position == 0 ? null : governorates[position - 1];
            load();
        });
        ChoiceChips.fillFilter(view.findViewById(R.id.group_service_type),
                R.string.filter_all_topics, ServiceType.values(), viewModel.type, type -> {
                    viewModel.type = type;
                    load();
                });
    }

    /** Demande au serveur les services des filtres choisis. */
    private void load() {
        DemoAccount account = DemoSession.getAccount();
        if (getView() == null || account == null) {
            return; // L'activité est en train de revenir à l'écran de bienvenue.
        }
        View progress = requireView().findViewById(R.id.progress_directory);
        progress.setVisibility(View.VISIBLE);
        DirectoryCopy copy = DirectoryCopy.of(requireContext());
        Governorate governorate = viewModel.governorate;
        ServiceType type = viewModel.type;
        ChifaaApi.loadServices(account.getAccessToken(),
                governorate == null ? null : governorate.getApiCode(),
                type == null ? null : type.getApiCode(), (json, error) -> {
            if (error == null && governorate == null && type == null) {
                copy.save(json); // Sans filtre, la réponse est l'annuaire entier.
            }
            if (getView() == null || governorate != viewModel.governorate
                    || type != viewModel.type) {
                return; // Écran fermé, ou filtre changé : une autre réponse va arriver.
            }
            progress.setVisibility(View.GONE);
            if (error != null) {
                showOffline(copy, error);
                return;
            }
            try {
                show(HelpService.listFromJson(json));
            } catch (JSONException exception) { throw new IllegalStateException(exception); }
        });
    }

    /** Serveur injoignable : la copie du téléphone, avec sa date. */
    private void showOffline(DirectoryCopy copy, String error) {
        List<HelpService> services = ChifaaApi.isOffline(error) ? copy.read() : null;
        String message = services == null ? getString(ApiErrors.messageOf(error))
                : getString(R.string.directory_offline, Dates.full(requireContext(), copy.savedOn()));
        show(services == null ? Collections.emptyList() : viewModel.filterOffline(services));
        if (services == null) {
            // Ce n'est pas « aucun service » : on ne sait pas.
            ((TextView) requireView().findViewById(R.id.text_service_count)).setText(message);
        }
        Snackbar.make(requireView(), message, Snackbar.LENGTH_INDEFINITE)
                .setAction(R.string.action_retry, v -> load()).show();
    }

    private void show(List<HelpService> services) {
        View view = requireView();
        ViewGroup list = view.findViewById(R.id.list_services);
        list.removeAllViews();
        for (HelpService service : services) {
            View card = LayoutInflater.from(list.getContext())
                    .inflate(R.layout.item_service, list, false);
            ((TextView) card.findViewById(R.id.text_service_name)).setText(service.name);
            ((TextView) card.findViewById(R.id.text_service_info)).setText(
                    ServiceFragment.info(requireContext(), service));
            card.setOnClickListener(v ->
                    DetailActivity.open(requireActivity(), Destination.SERVICE, service.id));
            list.addView(card);
        }
        boolean empty = services.isEmpty();
        view.findViewById(R.id.button_all_services)
                .setVisibility(empty && viewModel.hasFilter() ? View.VISIBLE : View.GONE);
        ((TextView) view.findViewById(R.id.text_service_count)).setText(empty
                ? getString(R.string.directory_empty)
                : getResources().getQuantityString(
                        R.plurals.service_count, services.size(), services.size()));
    }
}
