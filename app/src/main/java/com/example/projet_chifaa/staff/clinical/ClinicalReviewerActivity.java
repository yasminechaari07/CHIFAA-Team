package com.example.projet_chifaa.staff.clinical;

import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.staff.StaffActivity;
import com.example.projet_chifaa.staff.StaffRole;

/** Espace Relecteur clinique (B2) : fiches à valider et fiches déjà relues. */
public class ClinicalReviewerActivity extends StaffActivity {

    public ClinicalReviewerActivity() {
        super(StaffRole.CLINICAL_REVIEWER, R.layout.activity_clinical_reviewer);
    }

    @Override
    protected Fragment createTab(int tabId) {
        return tabId == R.id.staff_pending
                ? new PendingSheetsFragment() : new ReviewedSheetsFragment();
    }
}
