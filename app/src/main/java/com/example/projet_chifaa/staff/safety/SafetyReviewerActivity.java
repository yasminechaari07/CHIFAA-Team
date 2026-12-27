package com.example.projet_chifaa.staff.safety;

import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.staff.StaffActivity;
import com.example.projet_chifaa.staff.StaffRole;

/** Espace Référent sécurité (B3) : file des événements et événements attribués. */
public class SafetyReviewerActivity extends StaffActivity {

    public SafetyReviewerActivity() {
        super(StaffRole.SAFETY_REVIEWER, R.layout.activity_safety_reviewer);
    }

    @Override
    protected Fragment createTab(int tabId) {
        return tabId == R.id.staff_events
                ? new EventListFragment() : new MyEventsFragment();
    }
}
