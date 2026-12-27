package com.example.projet_chifaa.staff.safety;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.staff.StaffCard;
import com.example.projet_chifaa.staff.StaffListFragment;
import com.example.projet_chifaa.staff.label.EventSeverity;
import com.example.projet_chifaa.staff.label.EventStatus;
import com.example.projet_chifaa.staff.label.EventTrigger;
import com.example.projet_chifaa.staff.label.Labels;
import com.example.projet_chifaa.ui.ApiChoice;
import com.example.projet_chifaa.ui.Choice;
import com.example.projet_chifaa.ui.ChoiceChips;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** B3 : événements de sécurité, triés par gravité ou par date et filtrés par statut. */
public class EventListFragment extends StaffListFragment {

    private enum Sort implements Choice {
        SEVERITY(R.string.sort_severity), DATE(R.string.sort_date);

        @StringRes
        private final int labelRes;

        Sort(@StringRes int labelRes) {
            this.labelRes = labelRes;
        }

        @Override
        public int getLabelRes() {
            return labelRes;
        }
    }

    private Sort sort = Sort.SEVERITY;

    public EventListFragment() {
        this(R.string.staff_events_title);
    }

    protected EventListFragment(@StringRes int titleRes) {
        super(titleRes);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.findViewById(R.id.group_sort).setVisibility(View.VISIBLE);
        ChoiceChips.fill(view.findViewById(R.id.group_sort), Sort.values(), sort, choice -> {
            sort = choice;
            render();
        });
    }

    @Override
    protected String path() {
        return "/safety/events";
    }

    @Override
    protected Choice[] filters() {
        return EventStatus.values();
    }

    @Override
    protected boolean matches(JSONObject item, Choice filter) {
        return ((ApiChoice) filter).getApiCode().equals(item.optString("status"));
    }

    /** Le serveur trie déjà par gravité ; « Date » montre les plus récents d'abord. */
    @Override
    protected List<JSONObject> arrange(List<JSONObject> items) {
        if (sort == Sort.SEVERITY) {
            return items;
        }
        return items.stream()
                .sorted(Comparator.comparing((JSONObject item) -> item.optString("flaggedAt")).reversed())
                .collect(Collectors.toList());
    }

    @Override
    protected void bind(JSONObject item, StaffCard card) throws JSONException {
        String id = item.getString("eventId");
        String severity = item.getString("severity");
        String label = getString(R.string.event_severity,
                Labels.of(requireContext(), EventSeverity.values(), severity));
        boolean serious = EventSeverity.CRITICAL.getApiCode().equals(severity)
                || EventSeverity.HIGH.getApiCode().equals(severity);
        String reviewer = Labels.text(item, "reviewerId");
        String info = getString(R.string.event_card,
                Labels.dateTime(requireContext(), item.getString("flaggedAt")),
                reviewer == null ? getString(R.string.event_unassigned) : reviewer);
        if (!item.isNull("resolutionMinutes")) {
            info += "\n" + getString(R.string.event_delay,
                    Labels.delay(requireContext(), item.getLong("resolutionMinutes")));
        }
        if (!serious) {
            info = label + "\n" + info;
        }
        card.title(Labels.of(requireContext(), EventTrigger.values(), item.getString("triggerType")))
                .status(Labels.of(requireContext(), EventStatus.values(), item.getString("status")))
                .alert(serious ? label : null)
                .info(info)
                .onTap(() -> staffActivity().openScreen(EventFragment.open(id)));
    }
}
