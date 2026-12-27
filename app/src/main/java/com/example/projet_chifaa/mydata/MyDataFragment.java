package com.example.projet_chifaa.mydata;

import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.ApiErrors;
import com.example.projet_chifaa.api.ChifaaApi;
import com.example.projet_chifaa.registration.ConsentType;
import com.example.projet_chifaa.session.DemoAccount;
import com.example.projet_chifaa.session.DemoSession;
import com.example.projet_chifaa.staff.label.ConsentPurpose;
import com.example.projet_chifaa.staff.label.ConsentState;
import com.example.projet_chifaa.staff.label.Labels;
import com.example.projet_chifaa.staff.label.RequestType;
import com.example.projet_chifaa.ui.ChoiceChips;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * M7 et B5, côté utilisatrice : retirer ses consentements un par un, exporter ses données,
 * demander la suppression de son compte ou faire une autre demande, et lire les réponses de l'équipe.
 */
public class MyDataFragment extends Fragment {

    private static final String STATE_TYPE = "type";
    private static final String FILE_NAME = "chifaa-mes-donnees.";
    /** La suppression et le retrait d'un consentement ont leur propre bouton sur cet écran. */
    private static final RequestType[] OTHER_REQUESTS =
            {RequestType.ACCESS, RequestType.RECTIFICATION, RequestType.INCIDENT};

    /** L'utilisatrice choisit où enregistrer le fichier : aucune permission n'est nécessaire. */
    private final ActivityResultLauncher<String> jsonFile = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("application/json"), file -> export("json", file));
    private final ActivityResultLauncher<String> csvFile = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("text/csv"), file -> export("csv", file));

    @Nullable
    private RequestType type;
    /** Échanges en cours avec le serveur : la barre reste visible jusqu'au dernier. */
    private int pending;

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
        ChoiceChips.fill(view.findViewById(R.id.group_request_type), OTHER_REQUESTS, type,
                value -> type = value);
        view.findViewById(R.id.button_send_request).setOnClickListener(v -> confirm());
        view.findViewById(R.id.button_ask_deletion).setOnClickListener(v -> confirm(RequestType.DELETION));
        view.findViewById(R.id.button_export_json).setOnClickListener(v -> chooseFile(jsonFile, "json"));
        view.findViewById(R.id.button_export_csv).setOnClickListener(v -> chooseFile(csvFile, "csv"));
        pending = 0;
    }

    /** À chaque retour sur l'écran : l'équipe a pu traiter une demande ou enregistrer un retrait. */
    @Override
    public void onStart() {
        super.onStart();
        loadConsents();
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
        confirm(type);
    }

    private void confirm(RequestType chosen) {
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
        View button = requireView().findViewById(chosen == RequestType.DELETION
                ? R.id.button_ask_deletion : R.id.button_send_request);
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

    private void loadConsents() {
        DemoAccount account = DemoSession.getAccount();
        if (getView() == null || account == null) {
            return;
        }
        showProgress(true);
        ChifaaApi.loadMyConsents(account.getAccessToken(), (json, error) -> {
            if (getView() == null) {
                return;
            }
            showProgress(false);
            if (error != null) {
                showRetry(error);
                return;
            }
            try {
                showConsents(account, new JSONArray(json));
            } catch (JSONException exception) { throw new IllegalStateException(exception); }
        });
    }

    private void showConsents(DemoAccount account, JSONArray consents) throws JSONException {
        ViewGroup list = requireView().findViewById(R.id.list_my_consents);
        list.removeAllViews();
        for (int i = 0; i < consents.length(); i++) {
            JSONObject consent = consents.getJSONObject(i);
            String purpose = consent.getString("purpose");
            String status = consent.getString("status");
            String withdrawnAt = Labels.text(consent, "withdrawnAt");
            boolean given = ConsentState.GIVEN.getApiCode().equals(status);
            // Du plus ancien au plus récent : pour chaque finalité, le dernier l'emporte.
            for (ConsentType consentType : ConsentType.values()) {
                if (consentType.apiCode.equals(purpose)) {
                    account.setConsent(consentType, given);
                }
            }

            View card = LayoutInflater.from(list.getContext()).inflate(R.layout.item_my_consent, list, false);
            String title = Labels.of(requireContext(), ConsentPurpose.values(), purpose);
            setText(card, R.id.text_consent_purpose, title);
            setText(card, R.id.text_consent_status, withdrawnAt == null
                    ? Labels.of(requireContext(), ConsentState.values(), status)
                    : getString(R.string.consent_withdrawn_on, Labels.dateTime(requireContext(), withdrawnAt)));
            setText(card, R.id.text_consent_date, getString(R.string.my_consent_given_on,
                    Labels.dateTime(requireContext(), consent.getString("givenAt")),
                    consent.getString("version")));
            View withdraw = card.findViewById(R.id.button_withdraw_consent);
            withdraw.setVisibility(given ? View.VISIBLE : View.GONE);
            // Lu par TalkBack : sinon tous les boutons ont le même nom.
            withdraw.setContentDescription(getString(R.string.my_consent_withdraw) + ", " + title);
            String id = consent.getString("consentId");
            withdraw.setOnClickListener(v -> confirmWithdrawal(withdraw, id, purpose, title));
            list.addView(card);
        }
        requireView().findViewById(R.id.text_my_consents_empty)
                .setVisibility(consents.length() == 0 ? View.VISIBLE : View.GONE);
    }

    private void confirmWithdrawal(View button, String consentId, String purpose, String title) {
        String details = getString(R.string.my_consent_details, title);
        if (ConsentType.HEALTH_DATA.apiCode.equals(purpose)) {
            details += "\n\n" + getString(R.string.my_consent_details_health);
        } else if (ConsentType.SERVICE.apiCode.equals(purpose)) {
            details += "\n\n" + getString(R.string.my_consent_details_service);
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.my_consent_question)
                .setMessage(details)
                .setPositiveButton(R.string.my_consent_withdraw,
                        (dialog, which) -> withdraw(button, consentId, purpose))
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void withdraw(View button, String consentId, String purpose) {
        DemoAccount account = DemoSession.getAccount();
        if (getView() == null || account == null) {
            return;
        }
        button.setEnabled(false);
        showProgress(true);
        ChifaaApi.withdrawMyConsent(account.getAccessToken(), consentId, (json, error) -> {
            if (error == null && ConsentType.HEALTH_DATA.apiCode.equals(purpose)) {
                // Même si l'écran est déjà fermé : l'accueil doit masquer l'espace santé.
                account.setConsent(ConsentType.HEALTH_DATA, false);
            }
            if (getView() == null) {
                return;
            }
            showProgress(false);
            button.setEnabled(true);
            if (error != null && ChifaaApi.statusOf(error) != 409) {
                showMessage(ApiErrors.messageOf(error));
                return;
            }
            loadConsents();
            if (error != null) {
                showMessage(R.string.my_consent_not_active);
            } else if (ConsentType.SERVICE.apiCode.equals(purpose)) {
                offerDeletion();
            } else {
                showMessage(R.string.my_consent_withdrawn);
            }
        });
    }

    /** Sans l'accord pour le service, le compte reste ouvert : c'est à elle de demander sa suppression. */
    private void offerDeletion() {
        new MaterialAlertDialogBuilder(requireContext())
                .setMessage(R.string.my_consent_then_delete)
                .setPositiveButton(R.string.my_deletion_ask, (dialog, which) -> confirm(RequestType.DELETION))
                .setNegativeButton(R.string.answer_no, null)
                .show();
    }

    private void chooseFile(ActivityResultLauncher<String> launcher, String format) {
        try {
            launcher.launch(FILE_NAME + format);
        } catch (ActivityNotFoundException exception) {
            showMessage(R.string.my_export_file_error);
        }
    }

    /** @param file fichier vide créé par Android, ou null si l'utilisatrice a annulé */
    private void export(String format, @Nullable Uri file) {
        if (file == null) {
            return;
        }
        ContentResolver resolver = requireContext().getApplicationContext().getContentResolver();
        DemoAccount account = DemoSession.getAccount();
        if (getView() == null || account == null) {
            deleteFile(resolver, file);
            return;
        }
        showExporting(true);
        ChifaaApi.exportMyData(resolver, account.getAccessToken(), format, file, (nothing, error) -> {
            if (error != null) {
                deleteFile(resolver, file);
            }
            if (getView() == null) {
                return;
            }
            showExporting(false);
            showMessage(error == null ? R.string.my_export_done
                    : ChifaaApi.FILE_ERROR.equals(error) ? R.string.my_export_file_error
                    : ApiErrors.messageOf(error));
        });
    }

    /** Un export raté ne laisse pas de fichier vide sur le téléphone. */
    private static void deleteFile(ContentResolver resolver, Uri file) {
        try {
            DocumentsContract.deleteDocument(resolver, file);
        } catch (Exception exception) {
            Log.w("MyDataFragment", "Fichier vide non supprimé", exception);
        }
    }

    private void showExporting(boolean exporting) {
        showProgress(exporting);
        requireView().findViewById(R.id.button_export_json).setEnabled(!exporting);
        requireView().findViewById(R.id.button_export_csv).setEnabled(!exporting);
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
                showRetry(error);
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

    private void showRetry(String error) {
        Snackbar.make(requireView(), ApiErrors.messageOf(error), Snackbar.LENGTH_INDEFINITE)
                .setAction(R.string.action_retry, v -> {
                    loadConsents();
                    load();
                }).show();
    }

    private void showMessage(@StringRes int message) {
        Snackbar.make(requireView(), message, Snackbar.LENGTH_LONG).show();
    }

    private void showProgress(boolean started) {
        pending = Math.max(0, pending + (started ? 1 : -1));
        requireView().findViewById(R.id.progress_my_data)
                .setVisibility(pending > 0 ? View.VISIBLE : View.INVISIBLE);
    }
}
