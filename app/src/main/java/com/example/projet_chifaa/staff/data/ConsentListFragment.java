package com.example.projet_chifaa.staff.data;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.StaffApi;
import com.example.projet_chifaa.staff.StaffCard;
import com.example.projet_chifaa.staff.StaffListFragment;
import com.example.projet_chifaa.staff.label.ConsentPurpose;
import com.example.projet_chifaa.staff.label.ConsentState;
import com.example.projet_chifaa.staff.label.Labels;
import com.example.projet_chifaa.ui.ApiChoice;
import com.example.projet_chifaa.ui.Choice;

import org.json.JSONException;
import org.json.JSONObject;

/** Consentements, avec l'enregistrement d'un retrait demandé par une utilisatrice. */
public class ConsentListFragment extends StaffListFragment {

    public ConsentListFragment() {
        super(R.string.staff_tab_consents);
    }

    @Override
    protected String path() {
        return "/data/consents";
    }

    @Override
    protected Choice[] filters() {
        return ConsentState.values();
    }

    @Override
    protected boolean matches(JSONObject item, Choice filter) {
        return ((ApiChoice) filter).getApiCode().equals(item.optString("status"));
    }

    @Override
    protected void bind(JSONObject item, StaffCard card) throws JSONException {
        String id = item.getString("consentId");
        String status = item.getString("status");
        String withdrawnAt = Labels.text(item, "withdrawnAt");
        card.title(Labels.of(requireContext(), ConsentPurpose.values(), item.getString("purpose")))
                .status(Labels.of(requireContext(), ConsentState.values(), status))
                .info(getString(R.string.consent_card, id,
                        Labels.orNotSpecified(requireContext(), Labels.text(item, "userPid")),
                        Labels.dateTime(requireContext(), item.getString("givenAt")),
                        item.getString("version")))
                .alert(withdrawnAt == null ? null : getString(R.string.consent_withdrawn_on,
                        Labels.dateTime(requireContext(), withdrawnAt)));
        if (ConsentState.GIVEN.getApiCode().equals(status)) {
            card.button(R.string.action_withdraw_consent, () -> confirm(
                    R.string.withdraw_question, R.string.withdraw_details, () -> withdraw(id)));
        }
    }

    private void withdraw(String consentId) {
        send(null, callback -> StaffApi.post("/data/consents/" + consentId + "/withdraw", null, callback),
                json -> load());
    }
}
