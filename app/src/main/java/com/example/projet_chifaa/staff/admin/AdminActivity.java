package com.example.projet_chifaa.staff.admin;

import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.staff.StaffActivity;
import com.example.projet_chifaa.staff.StaffRole;

/** Espace Admin : comptes de l'équipe. Aucune donnée d'utilisatrice. */
public class AdminActivity extends StaffActivity {

    public AdminActivity() {
        super(StaffRole.ADMIN, R.layout.activity_admin);
    }

    @Override
    protected Fragment createTab(int tabId) {
        return new AccountListFragment();
    }
}
