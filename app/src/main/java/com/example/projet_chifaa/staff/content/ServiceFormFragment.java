package com.example.projet_chifaa.staff.content;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.StaffApi;
import com.example.projet_chifaa.directory.ServiceCost;
import com.example.projet_chifaa.directory.ServiceType;
import com.example.projet_chifaa.library.SheetLanguage;
import com.example.projet_chifaa.profile.Governorate;
import com.example.projet_chifaa.registration.FormFields;
import com.example.projet_chifaa.registration.RegistrationValidator;
import com.example.projet_chifaa.staff.StaffScreenFragment;
import com.example.projet_chifaa.staff.label.Labels;
import com.example.projet_chifaa.staff.label.VerificationMethod;
import com.example.projet_chifaa.ui.ApiChoice;
import com.example.projet_chifaa.ui.ChoiceChips;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

/** B4 : ajouter, modifier ou vérifier un service de l'annuaire. */
public class ServiceFormFragment extends StaffScreenFragment {

    private TextInputLayout nameLayout;
    private TextInputLayout addressLayout;
    private TextInputLayout phoneLayout;
    @Nullable
    private ServiceType type;
    @Nullable
    private Governorate governorate;
    @Nullable
    private ServiceCost cost;
    @Nullable
    private VerificationMethod method;
    private final Set<SheetLanguage> languages = EnumSet.noneOf(SheetLanguage.class);

    public ServiceFormFragment() {
        super(R.layout.fragment_service_form);
    }

    /** @param orgId null pour un nouveau service */
    static ServiceFormFragment open(@Nullable String orgId) {
        return forItem(new ServiceFormFragment(), orgId);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        nameLayout = view.findViewById(R.id.layout_service_name);
        addressLayout = view.findViewById(R.id.layout_service_address);
        phoneLayout = view.findViewById(R.id.layout_service_phone);
        View saveButton = view.findViewById(R.id.button_save_service);
        View verifyButton = view.findViewById(R.id.button_verify_service);
        saveButton.setOnClickListener(this::save);
        verifyButton.setOnClickListener(this::verify);
        if (item() == null) {
            verifyButton.setVisibility(View.GONE);
            showVerification(getString(R.string.service_form_new), false);
            showChoices();
        } else {
            saveButton.setEnabled(false);
            verifyButton.setEnabled(false);
            load("/content/services/" + item(), json -> {
                show(new JSONObject(json));
                saveButton.setEnabled(true);
                verifyButton.setEnabled(true);
            });
        }
    }

    private void show(JSONObject service) throws JSONException {
        FormFields.input(nameLayout).setText(service.getString("name"));
        FormFields.input(addressLayout).setText(Labels.text(service, "address"));
        FormFields.input(phoneLayout).setText(Labels.text(service, "phone"));
        type = ApiChoice.find(ServiceType.values(), service.getString("serviceType"));
        governorate = ApiChoice.find(Governorate.values(), service.getString("governorate"));
        cost = ApiChoice.find(ServiceCost.values(), Labels.text(service, "cost"));
        JSONArray codes = service.getJSONArray("languages");
        languages.clear();
        for (int i = 0; i < codes.length(); i++) {
            SheetLanguage language = ApiChoice.find(SheetLanguage.values(), codes.getString(i));
            if (language != null) {
                languages.add(language);
            }
        }
        showChoices();
        showVerification(service);
    }

    private void showVerification(JSONObject service) throws JSONException {
        boolean overdue = service.getBoolean("verificationOverdue");
        String date = getString(R.string.service_verified_on,
                Labels.date(requireContext(), service.getString("verifiedDate")));
        showVerification(overdue ? date + "\n" + getString(R.string.service_overdue_alert) : date, overdue);
    }

    private void showVerification(String text, boolean alert) {
        TextView notice = requireView().findViewById(R.id.text_service_verification);
        notice.setText(text);
        notice.setTextColor(com.google.android.material.color.MaterialColors.getColor(notice, alert
                ? androidx.appcompat.R.attr.colorError
                : com.google.android.material.R.attr.colorOnPrimaryContainer));
    }

    private void showChoices() {
        View view = requireView();
        ChoiceChips.fill(view.findViewById(R.id.group_service_form_type), ServiceType.values(), type,
                value -> type = value);
        ChoiceChips.fill(view.findViewById(R.id.group_service_cost), ServiceCost.values(), cost,
                value -> cost = value);
        ChoiceChips.fill(view.findViewById(R.id.group_service_method), VerificationMethod.values(), method,
                value -> method = value);
        // null : aucune langue n'en exclut une autre.
        ChoiceChips.fillMultiple(view.findViewById(R.id.group_service_languages), SheetLanguage.values(),
                languages, null, () -> { });

        MaterialAutoCompleteTextView input = view.findViewById(R.id.input_service_governorate);
        input.setSimpleItems(Arrays.stream(Governorate.values())
                .map(value -> getString(value.getLabelRes())).toArray(String[]::new));
        if (governorate != null) {
            input.setText(getString(governorate.getLabelRes()), false);
        }
        input.setOnItemClickListener((parent, item, position, id) ->
                governorate = Governorate.values()[position]);
    }

    private void save(View button) {
        String name = FormFields.text(nameLayout).trim();
        String address = FormFields.text(addressLayout).trim();
        String phone = FormFields.text(phoneLayout).trim();
        boolean valid = FormFields.showError(nameLayout,
                name.isEmpty() ? R.string.error_required : RegistrationValidator.OK)
                & FormFields.showError(phoneLayout, phone.isEmpty() || phone.matches("\\+?[0-9 ]{3,20}")
                ? RegistrationValidator.OK : R.string.service_phone_error);
        if (!valid || type == null || governorate == null || (item() == null && method == null)) {
            Snackbar.make(requireView(), R.string.service_form_error, Snackbar.LENGTH_LONG).show();
            return;
        }
        JSONObject service = new JSONObject();
        try {
            JSONArray codes = new JSONArray();
            for (SheetLanguage language : languages) {
                codes.put(language.getApiCode());
            }
            service.put("name", name);
            service.put("serviceType", type.getApiCode());
            service.put("governorate", governorate.getApiCode());
            service.put("address", address.isEmpty() ? JSONObject.NULL : address);
            service.put("phone", phone.isEmpty() ? JSONObject.NULL : phone);
            service.put("languages", codes);
            service.put("cost", cost == null ? JSONObject.NULL : cost.getApiCode());
            service.put("verificationMethod", method == null ? JSONObject.NULL : method.getApiCode());
        } catch (JSONException exception) { throw new IllegalStateException(exception); }
        send(button, callback -> {
            if (item() == null) {
                StaffApi.post("/content/services", service, callback);
            } else {
                StaffApi.put("/content/services/" + item(), service, callback);
            }
        }, json -> finishWith(R.string.staff_saved));
    }

    /** Vérifié aujourd'hui : l'alerte des 12 mois disparaît. Les champs en cours de saisie sont gardés. */
    private void verify(View button) {
        if (method == null) {
            Snackbar.make(requireView(), R.string.service_method_error, Snackbar.LENGTH_LONG).show();
            return;
        }
        JSONObject verification = new JSONObject();
        try {
            verification.put("verificationMethod", method.getApiCode());
        } catch (JSONException exception) { throw new IllegalStateException(exception); }
        send(button, callback -> StaffApi.post("/content/services/" + item() + "/verify",
                verification, callback), json -> {
            showVerification(new JSONObject(json));
            Snackbar.make(requireView(), R.string.service_verified, Snackbar.LENGTH_LONG).show();
        });
    }
}
