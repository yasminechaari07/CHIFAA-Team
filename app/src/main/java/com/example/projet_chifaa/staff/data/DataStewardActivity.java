package com.example.projet_chifaa.staff.data;

import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.staff.StaffActivity;
import com.example.projet_chifaa.staff.StaffRole;

/** Espace Responsable des données : consentements, demandes, identités et journal d'accès. */
public class DataStewardActivity extends StaffActivity {

    public DataStewardActivity() {
        super(StaffRole.DATA_STEWARD, R.layout.activity_data_steward);
    }

    @Override
    protected Fragment createTab(int tabId) {
        if (tabId == R.id.staff_consents) {
            return new ConsentListFragment();
        }
        if (tabId == R.id.staff_requests) {
            return new RequestListFragment();
        }
        if (tabId == R.id.staff_identities) {
            return new IdentityListFragment();
        }
        return new AccessLogFragment();
    }
}
