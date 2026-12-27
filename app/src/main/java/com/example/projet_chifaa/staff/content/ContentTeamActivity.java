package com.example.projet_chifaa.staff.content;

import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.staff.StaffActivity;
import com.example.projet_chifaa.staff.StaffRole;

/** Espace Équipe contenu : fiches (B2), annuaire (B4) et modules du jeu. */
public class ContentTeamActivity extends StaffActivity {

    public ContentTeamActivity() {
        super(StaffRole.CONTENT_TEAM, R.layout.activity_content_team);
    }

    @Override
    protected Fragment createTab(int tabId) {
        if (tabId == R.id.staff_sheets) {
            return new ContentSheetsFragment();
        }
        if (tabId == R.id.staff_services) {
            return new ServiceListFragment();
        }
        return new ModuleListFragment();
    }
}
