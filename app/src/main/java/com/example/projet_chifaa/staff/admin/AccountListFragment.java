package com.example.projet_chifaa.staff.admin;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.StaffApi;
import com.example.projet_chifaa.session.StaffAccount;
import com.example.projet_chifaa.session.StaffSession;
import com.example.projet_chifaa.staff.StaffCard;
import com.example.projet_chifaa.staff.StaffListFragment;
import com.example.projet_chifaa.staff.StaffRole;
import com.example.projet_chifaa.staff.label.Labels;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONException;
import org.json.JSONObject;

/** Comptes de l'équipe : en ajouter, en modifier, en désactiver ou en réactiver. */
public class AccountListFragment extends StaffListFragment {

    public AccountListFragment() {
        super(R.string.staff_accounts_title);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        showAddButton(R.string.action_add_account,
                () -> staffActivity().openScreen(AccountFormFragment.open(null)));
    }

    @Override
    protected String path() {
        return "/admin/accounts";
    }

    @Override
    protected void bind(JSONObject item, StaffCard card) throws JSONException {
        String staffId = item.getString("staffId");
        String login = item.getString("login");
        boolean active = item.getBoolean("active");
        StaffAccount me = StaffSession.getAccount();
        boolean mine = me != null && me.staffId.equals(staffId);

        card.title(login)
                .info(getString(R.string.account_info, staffId,
                        Labels.of(requireContext(), StaffRole.values(), item.getString("role"))))
                .status(!active ? null : getString(mine ? R.string.account_mine : R.string.account_active))
                .alert(active ? null : getString(R.string.account_disabled))
                .editButton(() -> staffActivity().openScreen(AccountFormFragment.open(item.toString())));
        if (!active) {
            card.button(R.string.action_enable_account, () -> confirm(R.string.account_enable_question,
                    getString(R.string.account_enable_details, login),
                    () -> change(staffId, "/reactivate", R.string.account_enable_done)));
        } else if (!mine) {
            card.button(R.string.action_disable_account, () -> confirm(R.string.account_disable_question,
                    getString(R.string.account_disable_details, login),
                    () -> change(staffId, "/deactivate", R.string.account_disable_done)));
        }
    }

    private void change(String staffId, String action, @StringRes int done) {
        send(null, callback -> StaffApi.post(path() + "/" + staffId + action, null, callback), json -> {
            Snackbar.make(requireView(), done, Snackbar.LENGTH_LONG).show();
            load();
        });
    }
}
