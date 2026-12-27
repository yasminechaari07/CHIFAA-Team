package com.example.projet_chifaa.home;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.IdRes;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.projet_chifaa.MainActivity;
import com.example.projet_chifaa.R;
import com.example.projet_chifaa.navigation.AppLanguage;
import com.example.projet_chifaa.navigation.Destination;
import com.example.projet_chifaa.navigation.DetailActivity;
import com.example.projet_chifaa.navigation.ScreenInsets;
import com.example.projet_chifaa.session.DemoAccount;
import com.example.projet_chifaa.session.DemoSession;
import com.example.projet_chifaa.ui.UserBackground;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

/** Espace principal : un onglet par module, le menu latéral et le menu du haut. */
public class HomeActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private BottomNavigationView tabs;
    private DrawerLayout drawer;
    private NavigationView drawerMenu;
    private OnBackPressedCallback backToHomeTab;
    private OnBackPressedCallback closeDrawer;

    /** Ouvre l'espace principal et oublie les écrans précédents. */
    public static void open(Context context) {
        openAlone(context, HomeActivity.class);
    }

    /** Retour à l'écran de bienvenue, sans historique. */
    public static void openWelcome(Context context) {
        openAlone(context, MainActivity.class);
    }

    private static void openAlone(Context context, Class<?> activity) {
        context.startActivity(new Intent(context, activity)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DemoAccount account = DemoSession.getAccount();
        if (account == null) {
            // Android a fermé l'application en arrière-plan : le compte fictif est oublié.
            openWelcome(this);
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        UserBackground.apply(this);
        setContentView(R.layout.activity_home);
        ScreenInsets.applyExceptBottom(findViewById(R.id.home_root));

        toolbar = findViewById(R.id.toolbar);
        toolbar.setSubtitle(R.string.role_user);
        toolbar.setOnMenuItemClickListener(this::onMenuItem);

        tabs = findViewById(R.id.bottom_navigation);
        tabs.getMenu().findItem(R.id.nav_health)
                .setVisible(Destination.HEALTH.isAllowed(account));
        tabs.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });
        // Rappuyer sur l'onglet affiché ne recharge pas l'écran.
        tabs.setOnItemReselectedListener(item -> {
        });

        // Depuis un autre onglet, « retour » ramène d'abord à l'accueil.
        backToHomeTab = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                tabs.setSelectedItemId(R.id.nav_home);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, backToHomeTab);
        setUpDrawer();

        if (savedInstanceState == null) {
            showTab(R.id.nav_home);
        }
    }

    @Override
    protected void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        if (tabs != null) {
            // Après une rotation, l'onglet sélectionné vient d'être restauré.
            refreshHealthAccess();
            updateBars(tabs.getSelectedItemId());
            closeDrawer.setEnabled(drawer.isDrawerOpen(GravityCompat.START));
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        refreshHealthAccess();
    }

    /** Le consentement santé a pu être retiré dans « Mes données » : l'espace santé disparaît aussitôt. */
    private void refreshHealthAccess() {
        if (tabs == null || DemoSession.getAccount() == null) {
            return;
        }
        boolean allowed = Destination.HEALTH.isAllowed(DemoSession.getAccount());
        tabs.getMenu().findItem(R.id.nav_health).setVisible(allowed);
        drawerMenu.getMenu().findItem(drawerId(Destination.HEALTH)).setVisible(allowed);
        if (!allowed && tabs.getSelectedItemId() == R.id.nav_health) {
            tabs.setSelectedItemId(R.id.nav_home);
        }
    }

    /** Menu latéral : un lien par module, dans l'ordre de {@link Destination}. */
    private void setUpDrawer() {
        drawer = findViewById(R.id.drawer_layout);
        drawerMenu = findViewById(R.id.navigation_drawer);
        Menu menu = drawerMenu.getMenu();
        for (Destination destination : Destination.values()) {
            if (destination.onHome) {
                menu.add(Menu.NONE, drawerId(destination), Menu.NONE, destination.titleRes)
                        .setIcon(destination.iconRes)
                        .setCheckable(destination.tabId != 0);
            }
        }
        toolbar.setNavigationOnClickListener(v -> drawer.openDrawer(GravityCompat.START));
        drawerMenu.setNavigationItemSelectedListener(item -> {
            drawer.closeDrawer(GravityCompat.START);
            openModule(Destination.values()[item.getItemId() - 1]);
            return false; // updateBars coche le module affiché.
        });

        // Menu ouvert : « retour » le ferme avant de changer d'écran.
        closeDrawer = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                drawer.closeDrawer(GravityCompat.START);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, closeDrawer);
        drawer.addDrawerListener(new DrawerLayout.SimpleDrawerListener() {
            @Override
            public void onDrawerOpened(View drawerView) {
                closeDrawer.setEnabled(true);
            }

            @Override
            public void onDrawerClosed(View drawerView) {
                closeDrawer.setEnabled(false);
            }
        });
    }

    /** Identifiant d'un module dans le menu latéral ; 0 est réservé par Android. */
    private static int drawerId(Destination destination) {
        return destination.ordinal() + 1;
    }

    /** Ouvre un module : dans son onglet s'il en a un, sinon par-dessus l'accueil. */
    void openModule(Destination destination) {
        if (destination.tabId != 0) {
            tabs.setSelectedItemId(destination.tabId);
        } else {
            DetailActivity.open(this, destination);
        }
    }

    private void showTab(@IdRes int tabId) {
        Destination destination = Destination.fromTab(tabId);
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragment_container,
                        destination == null ? new HomeFragment() : destination.createFragment())
                .commit();
        updateBars(tabId);
    }

    private void updateBars(@IdRes int tabId) {
        Destination destination = Destination.fromTab(tabId);
        toolbar.setTitle(destination == null ? R.string.app_name : destination.titleRes);
        backToHomeTab.setEnabled(destination != null);
        Menu menu = drawerMenu.getMenu();
        for (int i = 0; i < menu.size(); i++) {
            MenuItem item = menu.getItem(i);
            item.setChecked(destination != null && item.getItemId() == drawerId(destination));
        }
    }

    private boolean onMenuItem(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_profile) {
            openModule(Destination.PROFILE);
        } else if (id == R.id.action_my_data) {
            openModule(Destination.MY_DATA);
        } else if (id == R.id.action_about) {
            openModule(Destination.ABOUT);
        } else if (id == R.id.action_language) {
            AppLanguage.toggle(this);
        } else if (id == R.id.action_logout) {
            DemoSession.close();
            openWelcome(this);
        } else {
            return false;
        }
        return true;
    }
}
