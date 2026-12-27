package com.example.projet_chifaa.staff.data;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.StaffApi;
import com.example.projet_chifaa.registration.FormFields;
import com.example.projet_chifaa.registration.RegistrationValidator;
import com.example.projet_chifaa.session.StaffAccount;
import com.example.projet_chifaa.session.StaffSession;
import com.example.projet_chifaa.staff.StaffScreenFragment;
import com.example.projet_chifaa.staff.label.Labels;
import com.example.projet_chifaa.staff.label.RequestType;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONException;
import org.json.JSONObject;

/** B5 : prendre en charge une demande, puis la clore avec une réponse ou en supprimant le compte. */
public class RequestFragment extends StaffScreenFragment {

    private TextInputLayout outcomeLayout;
    private CompoundButton inpdp;

    public RequestFragment() {
        super(R.layout.fragment_request);
    }

    static RequestFragment open(String requestId) {
        return forItem(new RequestFragment(), requestId);
    }

    private String path() {
        return "/data/requests/" + item();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        outcomeLayout = view.findViewById(R.id.layout_request_outcome);
        inpdp = view.findViewById(R.id.check_inpdp);
        view.findViewById(R.id.button_take_request).setOnClickListener(button ->
                send(button, callback -> StaffApi.post(path() + "/take", null, callback),
                        json -> show(new JSONObject(json))));
        view.findViewById(R.id.button_close_request).setOnClickListener(this::close);
        view.findViewById(R.id.button_delete_account).setOnClickListener(this::askDeletion);
        load(path(), json -> show(new JSONObject(json)));
    }

    private void show(JSONObject request) throws JSONException {
        View view = requireView();
        String type = request.getString("type");
        String closedAt = Labels.text(request, "closedAt");
        String handledBy = Labels.text(request, "handledBy");
        boolean incident = RequestType.INCIDENT.getApiCode().equals(type);

        ViewGroup details = view.findViewById(R.id.list_request_details);
        details.removeAllViews();
        addDetail(details, R.string.request_type_label,
                Labels.of(requireContext(), RequestType.values(), type));
        addDetail(details, R.string.event_user_label,
                Labels.orNotSpecified(requireContext(), Labels.text(request, "userPid")));
        addDetail(details, R.string.request_received_label,
                Labels.dateTime(requireContext(), request.getString("receivedAt")));
        addDetail(details, R.string.event_reviewer_label,
                handledBy == null ? getString(R.string.event_unassigned) : handledBy);
        if (closedAt != null) {
            addDetail(details, R.string.request_closed_label, Labels.dateTime(requireContext(), closedAt));
            addDetail(details, R.string.request_outcome_label,
                    Labels.orNotSpecified(requireContext(), Labels.text(request, "outcome")));
            if (incident) {
                addDetail(details, R.string.request_inpdp, getString(
                        request.getBoolean("inpdpNotified") ? R.string.answer_yes : R.string.answer_no));
            }
        }

        StaffAccount account = StaffSession.getAccount();
        boolean mine = account != null && account.staffId.equals(handledBy);
        setVisible(R.id.button_take_request, closedAt == null && !mine);
        setVisible(R.id.group_closing, closedAt == null && mine);
        setVisible(R.id.check_inpdp, incident);
        boolean deletion = RequestType.DELETION.getApiCode().equals(type) && !request.isNull("userPid");
        setVisible(R.id.button_delete_account, deletion);
        ((TextView) view.findViewById(R.id.text_request_help)).setText(
                deletion ? R.string.request_help_deletion : R.string.request_help);
    }

    private void setVisible(int id, boolean visible) {
        requireView().findViewById(id).setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    /** Irréversible : « Supprimer » s'active seulement quand le numéro de la demande est recopié. */
    private void askDeletion(View button) {
        View content = getLayoutInflater().inflate(R.layout.dialog_delete_account, null);
        EditText input = content.findViewById(R.id.input_delete_confirmation);
        ((TextInputLayout) content.findViewById(R.id.layout_delete_confirmation))
                .setHint(getString(R.string.delete_account_hint, item()));
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_account_question)
                .setView(content)
                .setPositiveButton(R.string.delete_account_confirm, (d, which) -> deleteAccount(button))
                .setNegativeButton(R.string.action_cancel, null)
                .show();
        Button confirm = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        confirm.setEnabled(false);
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                confirm.setEnabled(text.toString().trim().equalsIgnoreCase(item()));
            }

            @Override
            public void afterTextChanged(Editable text) {
            }
        });
    }

    private void deleteAccount(View button) {
        JSONObject deletion = new JSONObject();
        try {
            deletion.put("confirmation", item());
        } catch (JSONException exception) { throw new IllegalStateException(exception); }
        send(button, callback -> StaffApi.post(path() + "/delete-account", deletion, callback),
                json -> finishWith(R.string.delete_account_done));
    }

    private void close(View button) {
        String outcome = FormFields.text(outcomeLayout).trim();
        if (!FormFields.showError(outcomeLayout,
                outcome.isEmpty() ? R.string.error_required : RegistrationValidator.OK)) {
            return;
        }
        confirm(R.string.request_close_question, R.string.request_close_details, () -> {
            JSONObject closing = new JSONObject();
            try {
                closing.put("outcome", outcome);
                closing.put("inpdpNotified", inpdp.isShown() && inpdp.isChecked());
            } catch (JSONException exception) { throw new IllegalStateException(exception); }
            send(button, callback -> StaffApi.post(path() + "/close", closing, callback),
                    json -> finishWith(R.string.request_closed));
        });
    }
}
