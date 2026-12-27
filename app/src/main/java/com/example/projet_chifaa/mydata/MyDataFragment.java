package com.example.projet_chifaa.mydata;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.ApiErrors;
import com.example.projet_chifaa.api.ChifaaApi;
import com.example.projet_chifaa.session.DemoAccount;
import com.example.projet_chifaa.session.DemoSession;
import com.example.projet_chifaa.staff.label.Labels;
import com.example.projet_chifaa.staff.label.RequestType;
import com.example.projet_chifaa.ui.ChoiceChips;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** B5, côté utilisatrice : faire une demande sur ses données et lire la réponse de l'équipe. */
public class MyDataFragment extends Fragment {

    private static final String STATE_TYPE = "type";

    @Nullable
    private RequestType type;

    public MyDataFragment() {
        super(R.layout.fragment_my_data);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        String savedType = savedInstanceState == null ? null : savedInstanceState.getString(STATE_TYPE);
        if (savedType != null) {
            type = RequestType.valueOf(savedType);
        }
        ChoiceChips.fill(view.findViewById(R.id.group_request_type), RequestType.values(), type,
                value -> type = value);
        view.findViewById(R.id.button_send_request).setOnClickListener(v -> confirm());
        load();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle state) {
        super.onSaveInstanceState(state);
        if (type != null) {
            state.putString(STATE_TYPE, type.name());
        }
    }

    private void confirm() {
        if (type == null) {
            showMessage(R.string.my_data_type_error);
            return;
        }
        RequestType chosen = type;
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.my_data_question)
                .setMessage(chosen == RequestType.DELETION
                        ? R.string.my_data_deletion_warning : chosen.getLabelRes())
                .setPositiveButton(R.string.action_send, (dialog, which) -> send(chosen))
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void send(RequestType chosen) {
        DemoAccount account = DemoSession.getAccount();
        if (getView() == null || account == null) {
            return; // L'activité est en train de revenir à l'écran de bienvenue.
        }
        View button = requireView().findViewById(R.id.button_send_request);
        button.setEnabled(false);
        showProgress(true);
        ChifaaApi.sendMyRequest(account.getAccessToken(), chosen.getApiCode(), (json, error) -> {
            if (getView() == null) {
                return;
            }
            showProgress(false);
            button.setEnabled(true);
            if (error == null) {
                showMessage(R.string.my_data_sent);
                load();
            } else {
                showMessage(ChifaaApi.statusOf(error) == 409
                        ? R.string.my_data_already_open : ApiErrors.messageOf(error));
            }
        });
    }

    private void load() {
        DemoAccount account = DemoSession.getAccount();
        if (getView() == null || account == null) {
            return;
        }
        showProgress(true);
        ChifaaApi.loadMyRequests(account.getAccessToken(), (json, error) -> {
            if (getView() == null) {
                return;
            }
            showProgress(false);
            if (error != null) {
                Snackbar.make(requireView(), ApiErrors.messageOf(error), Snackbar.LENGTH_INDEFINITE)
                        .setAction(R.string.action_retry, v -> load()).show();
                return;
            }
            try {
                show(new JSONArray(json));
            } catch (JSONException exception) { throw new IllegalStateException(exception); }
        });
    }

    private void show(JSONArray requests) throws JSONException {
        ViewGroup list = requireView().findViewById(R.id.list_my_requests);
        list.removeAllViews();
        for (int i = 0; i < requests.length(); i++) {
            JSONObject request = requests.getJSONObject(i);
            View card = LayoutInflater.from(list.getContext()).inflate(R.layout.item_request, list, false);
            setText(card, R.id.text_request_type, Labels.of(requireContext(), RequestType.values(),
                    request.getString("type")));
            setText(card, R.id.text_request_status, statusOf(request));
            setText(card, R.id.text_request_date, getString(R.string.my_data_sent_on,
                    request.getString("requestId"),
                    Labels.dateTime(requireContext(), request.getString("receivedAt"))));
            String outcome = Labels.text(request, "outcome");
            setText(card, R.id.text_request_outcome,
                    outcome == null ? null : getString(R.string.my_data_answer, outcome));
            list.addView(card);
        }
        requireView().findViewById(R.id.text_my_requests_empty)
                .setVisibility(requests.length() == 0 ? View.VISIBLE : View.GONE);
    }

    private String statusOf(JSONObject request) throws JSONException {
        String closedAt = Labels.text(request, "closedAt");
        return closedAt != null
                ? getString(R.string.request_closed_on, Labels.dateTime(requireContext(), closedAt))
                : getString(request.getBoolean("inProgress")
                        ? R.string.request_in_progress : R.string.request_open);
    }

    private static void setText(View card, int id, @Nullable String text) {
        TextView field = card.findViewById(id);
        field.setText(text);
        field.setVisibility(text == null ? View.GONE : View.VISIBLE);
    }

    private void showMessage(@StringRes int message) {
        Snackbar.make(requireView(), message, Snackbar.LENGTH_LONG).show();
    }

    private void showProgress(boolean visible) {
        requireView().findViewById(R.id.progress_my_data)
                .setVisibility(visible ? View.VISIBLE : View.INVISIBLE);
    }
}
