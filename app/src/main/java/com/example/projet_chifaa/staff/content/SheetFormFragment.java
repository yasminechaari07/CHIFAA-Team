package com.example.projet_chifaa.staff.content;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.StaffApi;
import com.example.projet_chifaa.library.EvidenceLevel;
import com.example.projet_chifaa.library.SheetLanguage;
import com.example.projet_chifaa.library.SheetStatus;
import com.example.projet_chifaa.library.SheetTopic;
import com.example.projet_chifaa.registration.FormFields;
import com.example.projet_chifaa.registration.RegistrationValidator;
import com.example.projet_chifaa.staff.StaffScreenFragment;
import com.example.projet_chifaa.staff.label.Labels;
import com.example.projet_chifaa.ui.ApiChoice;
import com.example.projet_chifaa.ui.ChoiceChips;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONException;
import org.json.JSONObject;

/** B2 : écrire ou modifier une fiche. Elle devra toujours être approuvée par un relecteur. */
public class SheetFormFragment extends StaffScreenFragment {

    private TextInputLayout titleLayout;
    private TextInputLayout textLayout;
    private TextInputLayout sourceLayout;
    @Nullable
    private SheetTopic topic;
    @Nullable
    private SheetLanguage language;
    @Nullable
    private EvidenceLevel evidence;

    public SheetFormFragment() {
        super(R.layout.fragment_sheet_form);
    }

    /** @param contentId null pour une nouvelle fiche */
    static SheetFormFragment open(@Nullable String contentId) {
        return forItem(new SheetFormFragment(), contentId);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        titleLayout = view.findViewById(R.id.layout_sheet_title);
        textLayout = view.findViewById(R.id.layout_sheet_text);
        sourceLayout = view.findViewById(R.id.layout_sheet_source);
        View saveButton = view.findViewById(R.id.button_save_sheet);
        saveButton.setOnClickListener(this::save);
        if (item() == null) {
            showNotice(getString(R.string.sheet_form_new));
            showChoices();
        } else {
            saveButton.setEnabled(false);
            load("/content/sheets/" + item(), json -> show(new JSONObject(json)));
        }
    }

    private void show(JSONObject sheet) throws JSONException {
        FormFields.input(titleLayout).setText(sheet.getString("title"));
        FormFields.input(textLayout).setText(sheet.getString("contentText"));
        FormFields.input(sourceLayout).setText(sheet.getString("sourceReference"));
        topic = ApiChoice.find(SheetTopic.values(), sheet.getString("topic"));
        language = ApiChoice.find(SheetLanguage.values(), sheet.getString("language"));
        evidence = ApiChoice.find(EvidenceLevel.values(), Labels.text(sheet, "evidenceLevel"));
        showChoices();

        String newer = Labels.text(sheet, "supersededBy");
        boolean draft = SheetStatus.DRAFT.getApiCode().equals(sheet.getString("status"));
        String version = sheet.getString("contentVersion");
        showNotice(newer != null ? getString(R.string.sheet_form_superseded, newer)
                : getString(draft ? R.string.sheet_form_draft : R.string.sheet_form_new_version, version));
        // Une ancienne version ne se modifie plus : il faut ouvrir la plus récente.
        requireView().findViewById(R.id.button_save_sheet).setEnabled(newer == null);
    }

    private void showNotice(String text) {
        ((TextView) requireView().findViewById(R.id.text_sheet_notice)).setText(text);
    }

    private void showChoices() {
        View view = requireView();
        ChoiceChips.fill(view.findViewById(R.id.group_sheet_topic), SheetTopic.values(), topic,
                value -> topic = value);
        ChoiceChips.fill(view.findViewById(R.id.group_sheet_language), SheetLanguage.values(), language,
                value -> language = value);
        ChoiceChips.fill(view.findViewById(R.id.group_sheet_evidence), EvidenceLevel.values(), evidence,
                value -> evidence = value);
    }

    @StringRes
    private static int required(TextInputLayout layout) {
        return FormFields.text(layout).trim().isEmpty() ? R.string.error_required : RegistrationValidator.OK;
    }

    private void save(View button) {
        boolean valid = FormFields.showError(titleLayout, required(titleLayout))
                & FormFields.showError(textLayout, required(textLayout))
                & FormFields.showError(sourceLayout, required(sourceLayout));
        if (!valid || topic == null || language == null) {
            Snackbar.make(requireView(), R.string.sheet_form_error, Snackbar.LENGTH_LONG).show();
            return;
        }
        JSONObject sheet = new JSONObject();
        try {
            sheet.put("title", FormFields.text(titleLayout).trim());
            sheet.put("topic", topic.getApiCode());
            sheet.put("language", language.getApiCode());
            sheet.put("contentText", FormFields.text(textLayout).trim());
            sheet.put("sourceReference", FormFields.text(sourceLayout).trim());
            sheet.put("evidenceLevel", evidence == null ? JSONObject.NULL : evidence.getApiCode());
        } catch (JSONException exception) { throw new IllegalStateException(exception); }
        send(button, callback -> {
            if (item() == null) {
                StaffApi.post("/content/sheets", sheet, callback);
            } else {
                StaffApi.put("/content/sheets/" + item(), sheet, callback);
            }
        }, json -> finishWith(R.string.sheet_form_saved));
    }
}
