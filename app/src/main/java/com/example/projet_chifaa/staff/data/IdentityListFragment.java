package com.example.projet_chifaa.staff.data;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.staff.StaffCard;
import com.example.projet_chifaa.staff.StaffListFragment;
import com.example.projet_chifaa.staff.label.Labels;

import org.json.JSONException;
import org.json.JSONObject;

/** Identités, désignées par leur pseudonyme : aucun numéro ni surnom dans la liste. */
public class IdentityListFragment extends StaffListFragment {

    public IdentityListFragment() {
        super(R.string.staff_tab_identities);
    }

    @Override
    protected String path() {
        return "/data/identities";
    }

    @Override
    protected void bind(JSONObject item, StaffCard card) throws JSONException {
        String id = item.getString("identityId");
        card.title(Labels.orNotSpecified(requireContext(), Labels.text(item, "userPid")))
                .info(getString(R.string.identity_created_on,
                        Labels.dateTime(requireContext(), item.getString("createdAt"))))
                .status(null).alert(null)
                .onTap(() -> staffActivity().openScreen(IdentityFragment.open(id)));
    }
}
