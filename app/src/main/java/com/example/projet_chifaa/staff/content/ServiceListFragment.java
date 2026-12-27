package com.example.projet_chifaa.staff.content;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.directory.ServiceType;
import com.example.projet_chifaa.profile.Governorate;
import com.example.projet_chifaa.staff.StaffCard;
import com.example.projet_chifaa.staff.StaffListFragment;
import com.example.projet_chifaa.staff.label.Labels;
import com.example.projet_chifaa.ui.Choice;

import org.json.JSONException;
import org.json.JSONObject;

/** B4 : annuaire. Les services à revérifier (plus de 12 mois) sont en tête, avec une alerte. */
public class ServiceListFragment extends StaffListFragment {

    private enum Filter implements Choice {
        OVERDUE;

        @Override
        @StringRes
        public int getLabelRes() {
            return R.string.service_to_verify;
        }
    }

    public ServiceListFragment() {
        super(R.string.staff_services_title);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        showAddButton(R.string.action_add_service,
                () -> staffActivity().openScreen(ServiceFormFragment.open(null)));
    }

    @Override
    protected String path() {
        return "/content/services";
    }

    @Override
    protected Choice[] filters() {
        return Filter.values();
    }

    @Override
    protected boolean matches(JSONObject item, Choice filter) {
        return item.optBoolean("verificationOverdue");
    }

    @Override
    protected void bind(JSONObject item, StaffCard card) throws JSONException {
        String id = item.getString("orgId");
        card.title(item.getString("name"))
                .info(getString(R.string.service_card,
                        Labels.of(requireContext(), ServiceType.values(), item.getString("serviceType")),
                        Labels.of(requireContext(), Governorate.values(), item.getString("governorate")),
                        Labels.date(requireContext(), item.getString("verifiedDate"))))
                .status(id)
                .alert(item.getBoolean("verificationOverdue")
                        ? getString(R.string.service_overdue_alert) : null)
                .onTap(() -> staffActivity().openScreen(ServiceFormFragment.open(id)));
    }
}
