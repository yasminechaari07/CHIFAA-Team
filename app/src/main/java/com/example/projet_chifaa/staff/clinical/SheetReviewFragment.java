package com.example.projet_chifaa.staff.clinical;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.StaffApi;
import com.example.projet_chifaa.library.EvidenceLevel;
import com.example.projet_chifaa.library.SheetLanguage;
import com.example.projet_chifaa.library.SheetStatus;
import com.example.projet_chifaa.library.SheetTopic;
import com.example.projet_chifaa.staff.DateField;
import com.example.projet_chifaa.staff.StaffScreenFragment;
import com.example.projet_chifaa.staff.label.Labels;
import com.example.projet_chifaa.ui.ApiChoice;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONException;
import org.json.JSONObject;

import java.time.LocalDate;

/**
 * B2 : lecture d'une fiche, puis approbation (dates de revue et d'expiration) ou retrait.
 * Le code du relecteur est enregistré par le serveur, d'après la personne connectée.
 */
public class SheetReviewFragment extends StaffScreenFragment {

    private DateField reviewDate;
    private DateField expiryDate;
    /** Version affichée : le serveur refuse l'approbation si la fiche a changé depuis. */
    private String version;

    public SheetReviewFragment() {
        super(R.layout.fragment_sheet_review);
    }

    static SheetReviewFragment open(String contentId) {
        return forItem(new SheetReviewFragment(), contentId);
    }

    private String path() {
        return "/review/sheets/" + item();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        LocalDate today = LocalDate.now();
        reviewDate = new DateField(this, view.findViewById(R.id.input_review_date),
                R.string.sheet_review_date, today);
        expiryDate = new DateField(this, view.findViewById(R.id.input_expiry_date),
                R.string.review_expiry_date, today.plusYears(1));
        view.findViewById(R.id.button_approve).setOnClickListener(this::approve);
        view.findViewById(R.id.button_retire).setOnClickListener(button -> confirm(
                R.string.retire_question, R.string.retire_details, () ->
                        send(button, callback -> StaffApi.post(path() + "/retire", null, callback),
                                json -> finishWith(R.string.sheet_retired))));
        load(path(), json -> show(new JSONObject(json)));
    }

    private void show(JSONObject sheet) throws JSONException {
        View view = requireView();
        version = sheet.getString("contentVersion");
        SheetStatus status = ApiChoice.find(SheetStatus.values(), sheet.getString("status"));
        ((TextView) view.findViewById(R.id.text_review_title)).setText(sheet.getString("title"));
        ((TextView) view.findViewById(R.id.text_review_content)).setText(sheet.getString("contentText"));

        ViewGroup details = view.findViewById(R.id.list_review_details);
        details.removeAllViews();
        addDetail(details, R.string.sheet_status_label,
                Labels.of(requireContext(), SheetStatus.values(), sheet.getString("status")));
        addDetail(details, R.string.sheet_version_label, version);
        addDetail(details, R.string.filter_topic_heading,
                Labels.of(requireContext(), SheetTopic.values(), sheet.getString("topic")));
        addDetail(details, R.string.filter_language_heading,
                Labels.of(requireContext(), SheetLanguage.values(), sheet.getString("language")));
        addDetail(details, R.string.sheet_source, sheet.getString("sourceReference"));
        addDetail(details, R.string.sheet_evidence, Labels.of(requireContext(),
                EvidenceLevel.values(), Labels.text(sheet, "evidenceLevel")));
        if (status != SheetStatus.DRAFT) {
            addDetail(details, R.string.sheet_review_date,
                    Labels.date(requireContext(), Labels.text(sheet, "reviewDate")));
            addDetail(details, R.string.review_expiry_date,
                    Labels.date(requireContext(), Labels.text(sheet, "expiryDate")));
            addDetail(details, R.string.review_reviewer, Labels.orNotSpecified(requireContext(),
                    Labels.text(sheet, "reviewerId")));
        }
        view.findViewById(R.id.group_approval)
                .setVisibility(status == SheetStatus.DRAFT ? View.VISIBLE : View.GONE);
        view.findViewById(R.id.button_retire)
                .setVisibility(status == SheetStatus.RETIRED ? View.GONE : View.VISIBLE);
    }

    private void approve(View button) {
        LocalDate today = LocalDate.now();
        if (reviewDate.get().isAfter(today) || !expiryDate.get().isAfter(today)) {
            Snackbar.make(requireView(), R.string.review_dates_error, Snackbar.LENGTH_LONG).show();
            return;
        }
        confirm(R.string.approve_question, R.string.approve_details, () -> {
            JSONObject approval = new JSONObject();
            try {
                approval.put("contentVersion", version);
                approval.put("reviewDate", reviewDate.get().toString());
                approval.put("expiryDate", expiryDate.get().toString());
            } catch (JSONException exception) { throw new IllegalStateException(exception); }
            send(button, callback -> StaffApi.post(path() + "/approve", approval, callback),
                    json -> finishWith(R.string.sheet_approved));
        });
    }
}
