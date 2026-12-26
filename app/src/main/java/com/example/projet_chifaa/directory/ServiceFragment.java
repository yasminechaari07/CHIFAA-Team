package com.example.projet_chifaa.directory;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.text.BidiFormatter;
import androidx.core.text.TextDirectionHeuristicsCompat;
import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.ApiErrors;
import com.example.projet_chifaa.api.ChifaaApi;
import com.example.projet_chifaa.navigation.DetailActivity;
import com.example.projet_chifaa.session.DemoAccount;
import com.example.projet_chifaa.session.DemoSession;
import com.example.projet_chifaa.ui.Dates;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONException;

import java.util.stream.Collectors;

/** Fiche d'un service : adresse, téléphone, langues, coût et dernière vérification. */
public class ServiceFragment extends Fragment {

    public ServiceFragment() {
        super(R.layout.fragment_service);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        DemoAccount account = DemoSession.getAccount();
        if (account == null) {
            return; // L'activité est en train de revenir à l'écran de bienvenue.
        }
        load(account, requireArguments().getString(DetailActivity.ARG_ITEM_ID, ""));
    }

    private void load(DemoAccount account, String id) {
        View progress = requireView().findViewById(R.id.progress_service);
        progress.setVisibility(View.VISIBLE);
        ChifaaApi.loadService(account.getAccessToken(), id, (json, error) -> {
            if (getView() == null) return;
            progress.setVisibility(View.GONE);
            if (ChifaaApi.statusOf(error) == 404) {
                Toast.makeText(requireContext(), R.string.error_service_unavailable,
                        Toast.LENGTH_LONG).show();
                requireActivity().finish();
                return;
            }
            if (error != null) {
                DirectoryCopy copy = DirectoryCopy.of(requireContext());
                HelpService saved = ChifaaApi.isOffline(error) ? copy.find(id) : null;
                if (saved != null) {
                    show(saved);
                }
                Snackbar.make(requireView(), saved == null
                                        ? getString(ApiErrors.messageOf(error))
                                        : getString(R.string.directory_offline,
                                                Dates.full(requireContext(), copy.savedOn())),
                                Snackbar.LENGTH_INDEFINITE)
                        .setAction(R.string.action_retry, v -> load(account, id)).show();
                return;
            }
            try {
                show(HelpService.fromJson(json));
            } catch (JSONException exception) { throw new IllegalStateException(exception); }
        });
    }

    private void show(HelpService service) {
        View view = requireView();
        view.findViewById(R.id.scroll_service).setVisibility(View.VISIBLE);
        ((TextView) view.findViewById(R.id.text_info)).setText(info(requireContext(), service));
        ((TextView) view.findViewById(R.id.text_name)).setText(service.name);

        ViewGroup details = view.findViewById(R.id.list_details);
        details.removeAllViews();
        addDetail(details, R.string.service_address, service.address);
        // Un numéro se lit toujours de gauche à droite, même en arabe.
        addDetail(details, R.string.service_phone, service.phone == null ? null
                : BidiFormatter.getInstance().unicodeWrap(service.phone,
                        TextDirectionHeuristicsCompat.LTR));
        addDetail(details, R.string.service_languages, service.languages.isEmpty() ? null
                : service.languages.stream().map(language -> getString(language.getLabelRes()))
                        .collect(Collectors.joining(getString(R.string.list_separator))));
        addDetail(details, R.string.service_cost, service.cost == null ? null
                : getString(service.cost.getLabelRes()));
        addDetail(details, R.string.service_verified_date, service.verifiedDate == null ? null
                : Dates.full(requireContext(), service.verifiedDate));

        view.findViewById(R.id.call_area)
                .setVisibility(service.phone == null ? View.GONE : View.VISIBLE);
        view.findViewById(R.id.button_call).setOnClickListener(v -> openDialer(service.phone));
    }

    /** ACTION_DIAL remplit le clavier téléphonique ; seule l'utilisatrice lance l'appel. */
    private void openDialer(String phone) {
        try {
            startActivity(new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null)));
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(requireContext(), R.string.error_no_dialer, Toast.LENGTH_LONG).show();
        }
    }

    private void addDetail(ViewGroup details, @StringRes int label, @Nullable String value) {
        View item = LayoutInflater.from(details.getContext())
                .inflate(R.layout.item_detail, details, false);
        ((TextView) item.findViewById(R.id.text_label)).setText(label);
        ((TextView) item.findViewById(R.id.text_value)).setText(
                value == null ? getString(R.string.not_specified) : value);
        details.addView(item);
    }

    /** « Type · Gouvernorat ». */
    static String info(Context context, HelpService service) {
        return context.getString(R.string.sheet_info,
                context.getString(service.type == null
                        ? R.string.not_specified : service.type.getLabelRes()),
                context.getString(service.governorate == null
                        ? R.string.not_specified : service.governorate.getLabelRes()));
    }
}
