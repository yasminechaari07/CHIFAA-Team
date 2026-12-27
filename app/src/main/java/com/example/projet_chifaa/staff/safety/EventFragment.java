package com.example.projet_chifaa.staff.safety;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.StaffApi;
import com.example.projet_chifaa.staff.StaffScreenFragment;
import com.example.projet_chifaa.staff.label.EventAction;
import com.example.projet_chifaa.staff.label.EventSeverity;
import com.example.projet_chifaa.staff.label.EventStatus;
import com.example.projet_chifaa.staff.label.EventTrigger;
import com.example.projet_chifaa.staff.label.Labels;
import com.example.projet_chifaa.ui.ApiChoice;
import com.example.projet_chifaa.ui.ChoiceChips;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** B3 : suivi d'un événement : référent, statut, action menée et délai de résolution. */
public class EventFragment extends StaffScreenFragment {

    /** null = attribué à personne. */
    @Nullable
    private String reviewer;
    private EventStatus status;
    @Nullable
    private EventAction action;

    public EventFragment() {
        super(R.layout.fragment_event);
    }

    static EventFragment open(String eventId) {
        return forItem(new EventFragment(), eventId);
    }

    private String path() {
        return "/safety/events/" + item();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.findViewById(R.id.button_save_event).setOnClickListener(this::save);
        load(path(), json -> {
            show(new JSONObject(json));
            load("/safety/reviewers", reviewers -> showReviewers(new JSONArray(reviewers)));
        });
    }

    private void show(JSONObject event) throws JSONException {
        View view = requireView();
        reviewer = Labels.text(event, "reviewerId");
        status = ApiChoice.find(EventStatus.values(), event.getString("status"));
        action = ApiChoice.find(EventAction.values(), Labels.text(event, "actionTaken"));

        ViewGroup details = view.findViewById(R.id.list_event_details);
        details.removeAllViews();
        addDetail(details, R.string.event_trigger_label,
                Labels.of(requireContext(), EventTrigger.values(), event.getString("triggerType")));
        addDetail(details, R.string.event_severity_label,
                Labels.of(requireContext(), EventSeverity.values(), event.getString("severity")));
        addDetail(details, R.string.event_user_label,
                Labels.orNotSpecified(requireContext(), Labels.text(event, "userPid")));
        addDetail(details, R.string.event_flagged_label,
                Labels.dateTime(requireContext(), event.getString("flaggedAt")));
        addDetail(details, R.string.event_delay_label, event.isNull("resolutionMinutes")
                ? getString(R.string.event_not_resolved)
                : Labels.delay(requireContext(), event.getLong("resolutionMinutes")));

        ChipGroup statuses = view.findViewById(R.id.group_event_status);
        statuses.removeAllViews();
        ChoiceChips.fill(statuses, EventStatus.values(), status, value -> status = value);
        ChipGroup actions = view.findViewById(R.id.group_event_action);
        actions.removeAllViews();
        ChoiceChips.fill(actions, EventAction.values(), action, value -> action = value);
    }

    private void showReviewers(JSONArray codes) throws JSONException {
        // Première ligne : personne.
        String[] labels = new String[codes.length() + 1];
        labels[0] = getString(R.string.event_unassigned);
        for (int i = 0; i < codes.length(); i++) {
            labels[i + 1] = codes.getString(i);
        }
        MaterialAutoCompleteTextView input = requireView().findViewById(R.id.input_event_reviewer);
        input.setSimpleItems(labels);
        input.setText(reviewer == null ? labels[0] : reviewer, false);
        input.setOnItemClickListener((parent, item, position, id) ->
                reviewer = position == 0 ? null : labels[position]);
    }

    private void save(View button) {
        if (status == null) {
            return; // L'événement n'est pas encore chargé.
        }
        boolean finished = status == EventStatus.RESOLVED || status == EventStatus.CLOSED;
        int problem = status != EventStatus.OPEN && reviewer == null ? R.string.event_reviewer_error
                : finished && action == null ? R.string.event_action_error : 0;
        if (problem != 0) {
            Snackbar.make(requireView(), problem, Snackbar.LENGTH_LONG).show();
            return;
        }
        JSONObject update = new JSONObject();
        try {
            update.put("reviewerId", reviewer == null ? JSONObject.NULL : reviewer);
            update.put("status", status.getApiCode());
            update.put("actionTaken", action == null ? JSONObject.NULL : action.getApiCode());
        } catch (JSONException exception) { throw new IllegalStateException(exception); }
        send(button, callback -> StaffApi.put(path(), update, callback),
                json -> finishWith(R.string.staff_saved));
    }
}
