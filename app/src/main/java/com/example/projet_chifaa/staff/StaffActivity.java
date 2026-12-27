package com.example.projet_chifaa.staff;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.IdRes;
import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.home.HomeActivity;
import com.example.projet_chifaa.navigation.AppLanguage;
import com.example.projet_chifaa.navigation.ScreenInsets;
import com.example.projet_chifaa.session.StaffAccount;
import com.example.projet_chifaa.session.StaffSession;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Base des espaces de l'équipe : contrôle du rôle, titre, onglets et déconnexion.
 *
 * <p>Chaque rôle a sa propre activité, son layout et son menu. Le contrôle fait ici évite
 * d'afficher un mauvais écran ; les données, elles, sont protégées par le serveur.</p>
 */
public abstract class StaffActivity extends AppCompatActivity {

    private final StaffRole role;
    @LayoutRes
    private final int layout;

    private MaterialToolbar toolbar;
    private BottomNavigationView tabs;
    private OnBackPressedCallback goBack;

    protected StaffActivity(StaffRole role, @LayoutRes int layout) {
        this.role = role;
        this.layout = layout;
    }

    /** Écran d'un onglet, hors tableau de bord. */
    protected abstract Fragment createTab(@IdRes int tabId);

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StaffAccount account = StaffSession.getAccount();
        if (account == null || account.role != role) {
            // Personne n'est connecté, ou c'est un autre rôle : cet espace reste fermé.
            HomeActivity.openWelcome(this);
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(layout);
        ScreenInsets.applyExceptBottom(findViewById(R.id.staff_root));
        ScreenInsets.applyKeyboard(findViewById(R.id.fragment_container));

        toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(role.getLabelRes());
        toolbar.setSubtitle(getString(R.string.staff_code, account.staffId));
        toolbar.setOnMenuItemClickListener(this::onMenuItem);
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        tabs = findViewById(R.id.bottom_navigation);
        tabs.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });
        // Rappuyer sur l'onglet affiché ferme le détail ouvert, s'il y en a un.
        tabs.setOnItemReselectedListener(item -> closeScreens());

        // « Retour » : ferme le détail, puis ramène au tableau de bord, puis quitte.
        goBack = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                if (hasOpenScreen()) {
                    getSupportFragmentManager().popBackStack();
                } else {
                    tabs.setSelectedItemId(R.id.staff_home);
                }
            }
        };
        getOnBackPressedDispatcher().addCallback(this, goBack);
        getSupportFragmentManager().addOnBackStackChangedListener(this::updateBars);

        if (savedInstanceState == null) {
            showTab(R.id.staff_home);
        }
    }

    @Override
    protected void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        if (tabs != null) {
            updateBars();
        }
    }

    /** Ouvre un onglet depuis une carte du tableau de bord. */
    void selectTab(@IdRes int tabId) {
        tabs.setSelectedItemId(tabId);
    }

    /** Ouvre un détail ou un formulaire par-dessus l'onglet affiché. */
    public void openScreen(Fragment fragment) {
        if (hasOpenScreen()) {
            return; // Double appui.
        }
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
        getSupportFragmentManager().executePendingTransactions();
    }

    /** Revient à la liste, qui se recharge. */
    public void closeScreens() {
        if (hasOpenScreen()) {
            getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        }
    }

    private boolean hasOpenScreen() {
        return getSupportFragmentManager().getBackStackEntryCount() > 0;
    }

    private void showTab(@IdRes int tabId) {
        closeScreens();
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragment_container,
                        tabId == R.id.staff_home ? new StaffDashboardFragment() : createTab(tabId))
                .commit();
        goBack.setEnabled(tabId != R.id.staff_home);
    }

    private void updateBars() {
        boolean open = hasOpenScreen();
        goBack.setEnabled(open || tabs.getSelectedItemId() != R.id.staff_home);
        if (open) {
            toolbar.setNavigationIcon(R.drawable.ic_arrow_back);
            toolbar.setNavigationContentDescription(R.string.action_back);
        } else {
            toolbar.setNavigationIcon(null);
        }
    }

    private boolean onMenuItem(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            StaffSession.close();
            HomeActivity.openWelcome(this);
            return true;
        }
        if (item.getItemId() == R.id.action_language) {
            AppLanguage.toggle(this);
            return true;
        }
        return false;
    }
}
