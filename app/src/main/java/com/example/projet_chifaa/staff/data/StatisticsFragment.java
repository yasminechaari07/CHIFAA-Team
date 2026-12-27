package com.example.projet_chifaa.staff.data;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.profile.AgeBand;
import com.example.projet_chifaa.profile.Governorate;
import com.example.projet_chifaa.profile.PreferredLanguage;
import com.example.projet_chifaa.staff.StaffScreenFragment;
import com.example.projet_chifaa.staff.label.ConsentPurpose;
import com.example.projet_chifaa.staff.label.RequestType;
import com.example.projet_chifaa.ui.Choice;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.function.Function;

/**
 * B7 : statistiques agrégées. Un groupe de moins de 5 personnes est affiché « Masqué » :
 * son chiffre n'est même pas envoyé par le serveur.
 */
public class StatisticsFragment extends StaffScreenFragment {

    public StatisticsFragment() {
        super(R.layout.fragment_statistics);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        load("/data/statistics", json -> show(new JSONObject(json)));
    }

    private void show(JSONObject statistics) throws JSONException {
        boolean hidden = statistics.isNull("users");
        int users = hidden ? 0 : statistics.getInt("users");
        ((TextView) requireView().findViewById(R.id.text_total_users)).setText(
                hidden ? getString(R.string.statistics_hidden) : String.valueOf(users));

        ViewGroup list = requireView().findViewById(R.id.list_statistics);
        list.removeAllViews();
        addSection(list, R.string.statistics_age, AgeBand.values(), age -> age.apiCode,
                statistics.getJSONObject("ageBands"), users);
        addSection(list, R.string.statistics_language, PreferredLanguage.values(), language -> language.apiCode,
                statistics.getJSONObject("languages"), users);
        addSection(list, R.string.statistics_governorate, Governorate.values(), place -> place.apiCode,
                statistics.getJSONObject("governorates"), users);
        addSection(list, R.string.statistics_consents, ConsentPurpose.values(), ConsentPurpose::getApiCode,
                statistics.getJSONObject("consents"), users);
        addSection(list, R.string.statistics_requests, RequestType.values(), RequestType::getApiCode,
                statistics.getJSONObject("requests"), users);
    }

    /** Une barre par groupe visible, puis une seule ligne pour tous les groupes masqués. */
    private <T extends Choice> void addSection(ViewGroup list, @StringRes int title, T[] values,
                                               Function<T, String> code, JSONObject counts, int users) {
        LayoutInflater inflater = LayoutInflater.from(list.getContext());
        TextView heading = (TextView) inflater.inflate(R.layout.item_statistic_heading, list, false);
        heading.setText(title);
        list.addView(heading);
        int masked = 0;
        for (T value : values) {
            int people = counts.optInt(code.apply(value), 0);
            if (people == 0) {
                masked++;
                continue;
            }
            View row = inflater.inflate(R.layout.item_statistic, list, false);
            ((TextView) row.findViewById(R.id.text_statistic_label)).setText(value.getLabelRes());
            ((TextView) row.findViewById(R.id.text_statistic_value)).setText(String.valueOf(people));
            LinearProgressIndicator bar = row.findViewById(R.id.bar_statistic);
            bar.setMax(users);
            bar.setProgress(people);
            list.addView(row);
        }
        if (masked > 0) {
            View row = inflater.inflate(R.layout.item_statistic, list, false);
            ((TextView) row.findViewById(R.id.text_statistic_label)).setText(
                    masked == values.length ? getString(R.string.statistics_all_groups)
                            : getResources().getQuantityString(
                                    R.plurals.statistics_masked_groups, masked, masked));
            ((TextView) row.findViewById(R.id.text_statistic_value)).setText(R.string.statistics_hidden);
            row.findViewById(R.id.bar_statistic).setVisibility(View.GONE);
            list.addView(row);
        }
    }
}
