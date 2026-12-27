package com.example.projet_chifaa.staff.data;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.staff.StaffCard;
import com.example.projet_chifaa.staff.StaffScreenFragment;
import com.example.projet_chifaa.staff.label.AccessAction;
import com.example.projet_chifaa.staff.label.AccessPeriod;
import com.example.projet_chifaa.staff.label.AccessPurpose;
import com.example.projet_chifaa.staff.label.AccessedTable;
import com.example.projet_chifaa.staff.label.Labels;
import com.example.projet_chifaa.ui.ChoiceChips;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.Instant;

/**
 * B6 : journal d'accès, filtré par le serveur et affiché page par page.
 * Un appui sur une ligne montre tous les accès au même élément. Personne ne peut modifier le journal.
 */
public class AccessLogFragment extends StaffScreenFragment {

    /** Valeur du serveur quand toute une liste a été consultée. */
    private static final String WHOLE_LIST = "liste";

    @Nullable
    private String staffId;
    @Nullable
    private AccessAction action;
    @Nullable
    private AccessPeriod period;
    @Nullable
    private String recordRef;
    private int page;
    /** Change à chaque nouveau filtre : la réponse d'un ancien filtre est ignorée. */
    private int search;

    public AccessLogFragment() {
        super(R.layout.fragment_access_log);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ChoiceChips.fillFilter(view.findViewById(R.id.group_log_period), R.string.period_all,
                AccessPeriod.values(), period, value -> {
                    period = value;
                    reload();
                });
        ChoiceChips.fillFilter(view.findViewById(R.id.group_log_action), R.string.filter_all_topics,
                AccessAction.values(), action, value -> {
                    action = value;
                    reload();
                });
        view.findViewById(R.id.button_log_item).setOnClickListener(v -> {
            recordRef = null;
            reload();
        });
        view.findViewById(R.id.button_log_more).setOnClickListener(v -> {
            page++;
            loadPage();
        });
        reload();
    }

    /** Un filtre a changé : retour à la première page. */
    private void reload() {
        page = 0;
        search++;
        Button item = requireView().findViewById(R.id.button_log_item);
        item.setVisibility(recordRef == null ? View.GONE : View.VISIBLE);
        item.setText(getString(R.string.access_log_item, recordRef));
        loadPage();
    }

    private void loadPage() {
        requireView().findViewById(R.id.button_log_more).setVisibility(View.GONE);
        int current = search;
        load(path(), json -> {
            if (current == search) {
                show(new JSONObject(json));
            }
        });
    }

    private String path() {
        Uri.Builder path = new Uri.Builder().path("/data/access-log")
                .appendQueryParameter("page", String.valueOf(page));
        if (staffId != null) path.appendQueryParameter("staffId", staffId);
        if (action != null) path.appendQueryParameter("action", action.getApiCode());
        if (recordRef != null) path.appendQueryParameter("recordRef", recordRef);
        if (period != null) path.appendQueryParameter("from", period.start(Instant.now()).toString());
        return path.build().toString();
    }

    private void show(JSONObject answer) throws JSONException {
        View view = requireView();
        ViewGroup list = view.findViewById(R.id.list_log);
        if (page == 0) {
            list.removeAllViews();
            showStaff(answer.getJSONArray("staffIds"));
        }
        JSONArray lines = answer.getJSONArray("lines");
        for (int i = 0; i < lines.length(); i++) {
            addLine(list, lines.getJSONObject(i));
        }
        int total = answer.getInt("total");
        ((TextView) view.findViewById(R.id.text_log_count)).setText(total == 0
                ? getString(R.string.staff_list_empty)
                : getString(R.string.access_log_count, list.getChildCount(), total));
        view.findViewById(R.id.button_log_more).setVisibility(
                lines.length() > 0 && list.getChildCount() < total ? View.VISIBLE : View.GONE);
    }

    /** Filtre par personne : « Tous », puis les codes présents dans le journal. */
    private void showStaff(JSONArray codes) throws JSONException {
        String[] labels = new String[codes.length() + 1];
        labels[0] = getString(R.string.access_log_everyone);
        for (int i = 0; i < codes.length(); i++) {
            labels[i + 1] = codes.getString(i);
        }
        MaterialAutoCompleteTextView input = requireView().findViewById(R.id.input_log_staff);
        input.setSimpleItems(labels);
        input.setText(staffId == null ? labels[0] : staffId, false);
        input.setOnItemClickListener((parent, item, position, id) -> {
            staffId = position == 0 ? null : labels[position];
            reload();
        });
    }

    private void addLine(ViewGroup list, JSONObject line) throws JSONException {
        String ref = line.getString("recordRef");
        boolean wholeList = WHOLE_LIST.equals(ref);
        StaffCard card = new StaffCard(list)
                .title(getString(R.string.access_card_title, line.getString("staffId"),
                        Labels.of(requireContext(), AccessedTable.values(), line.getString("tableName"))))
                .status(Labels.of(requireContext(), AccessAction.values(), line.getString("action")))
                .info(getString(R.string.access_card,
                        Labels.dateTime(requireContext(), line.getString("accessedAt")),
                        Labels.of(requireContext(), AccessPurpose.values(), line.getString("purpose")),
                        wholeList ? getString(R.string.access_whole_list) : ref))
                .alert(null);
        if (!wholeList && recordRef == null) {
            card.onTap(() -> {
                recordRef = ref;
                reload();
            });
        }
    }
}
