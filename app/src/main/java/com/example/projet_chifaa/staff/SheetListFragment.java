package com.example.projet_chifaa.staff;

import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.library.SheetLanguage;
import com.example.projet_chifaa.library.SheetStatus;
import com.example.projet_chifaa.library.SheetTopic;
import com.example.projet_chifaa.staff.label.Labels;
import com.example.projet_chifaa.ui.ApiChoice;
import com.example.projet_chifaa.ui.Choice;

import org.json.JSONException;
import org.json.JSONObject;

/** B2 : cartes des fiches, communes au relecteur clinique et à l'équipe contenu. */
public abstract class SheetListFragment extends StaffListFragment {

    protected SheetListFragment(@StringRes int titleRes) {
        super(titleRes);
    }

    /** Écran ouvert par une carte : relecture ou modification. */
    protected abstract Fragment openSheet(String contentId);

    @Override
    protected boolean matches(JSONObject item, Choice filter) {
        return ((ApiChoice) filter).getApiCode().equals(item.optString("status"));
    }

    @Override
    protected void bind(JSONObject item, StaffCard card) throws JSONException {
        String id = item.getString("contentId");
        String newer = Labels.text(item, "supersededBy");
        card.title(item.getString("title"))
                .status(Labels.of(requireContext(), SheetStatus.values(), item.getString("status")))
                .info(getString(R.string.sheet_card, id, item.getString("contentVersion"),
                        Labels.of(requireContext(), SheetTopic.values(), item.getString("topic")),
                        Labels.of(requireContext(), SheetLanguage.values(), item.getString("language"))))
                .alert(newer == null ? null : getString(R.string.sheet_newer_version, newer))
                .onTap(() -> staffActivity().openScreen(openSheet(id)));
    }
}
