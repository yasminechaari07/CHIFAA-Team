package com.example.projet_chifaa.navigation;

import androidx.annotation.DrawableRes;
import androidx.annotation.IdRes;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.companion.ChatFragment;
import com.example.projet_chifaa.companion.ChatHistoryFragment;
import com.example.projet_chifaa.directory.DirectoryFragment;
import com.example.projet_chifaa.directory.ServiceFragment;
import com.example.projet_chifaa.game.GameFragment;
import com.example.projet_chifaa.health.CareJourneyFragment;
import com.example.projet_chifaa.health.CheckinFragment;
import com.example.projet_chifaa.health.CheckinHistoryFragment;
import com.example.projet_chifaa.health.FertilityFragment;
import com.example.projet_chifaa.health.HealthFragment;
import com.example.projet_chifaa.library.LibraryFragment;
import com.example.projet_chifaa.library.SheetFragment;
import com.example.projet_chifaa.mydata.MyDataFragment;
import com.example.projet_chifaa.profile.ProfileFragment;
import com.example.projet_chifaa.registration.ConsentType;
import com.example.projet_chifaa.session.DemoAccount;

/**
 * Les écrans de l'application, ouverts par un onglet ou par une carte.
 *
 * <p>Quand un module sera prêt, il suffira de renvoyer son écran
 * dans {@link #createFragment()}.</p>
 */
public enum Destination {
    // Modules : leur ordre ici est celui du menu latéral.
    COMPANION("M5", true, R.id.nav_companion, R.drawable.ic_chat,
            R.string.nav_companion, R.string.nav_companion_description),
    DIRECTORY("M6", true, R.id.nav_directory, R.drawable.ic_place,
            R.string.nav_directory, R.string.nav_directory_description),
    GAME("Jeu", true, 0, R.drawable.ic_game,
            R.string.nav_game, R.string.nav_game_description),
    LIBRARY("M4", true, R.id.nav_library, R.drawable.ic_library,
            R.string.nav_library, R.string.nav_library_description),
    HEALTH("M3", true, R.id.nav_health, R.drawable.ic_heart,
            R.string.nav_health, R.string.nav_health_description),
    PROFILE("M2", true, 0, R.drawable.ic_person,
            R.string.nav_profile, R.string.nav_profile_description),
    MY_DATA("M7", true, 0, R.drawable.ic_lock,
            R.string.nav_my_data, R.string.nav_my_data_description),

    // Écrans ouverts depuis l'espace santé.
    CARE_JOURNEY("M3", false, 0, R.drawable.ic_journey,
            R.string.journey_title, R.string.journey_description),
    CHECKIN("M3", false, 0, R.drawable.ic_calendar,
            R.string.checkin_title, R.string.checkin_description),
    CHECKIN_HISTORY("M3", false, 0, R.drawable.ic_chart,
            R.string.history_title, R.string.history_description),
    FERTILITY("M3", false, 0, R.drawable.ic_leaf,
            R.string.fertility_title, R.string.fertility_description),

    /** S'ouvre avec l'identifiant d'une fiche. */
    SHEET("M4", false, 0, R.drawable.ic_library,
            R.string.sheet_title, R.string.nav_library_description),
    /** S'ouvre avec l'identifiant d'un service. */
    SERVICE("M6", false, 0, R.drawable.ic_place,
            R.string.service_title, R.string.nav_directory_description),
    CHAT_HISTORY("M5", false, 0, R.drawable.ic_chat,
            R.string.chat_history_title, R.string.nav_companion_description),
    /** S'ouvre avec l'identifiant d'une conversation. */
    CHAT("M5", false, 0, R.drawable.ic_chat,
            R.string.nav_companion, R.string.nav_companion_description),
    ABOUT("M1", false, 0, R.drawable.ic_heart,
            R.string.about_title, R.string.about_intro);

    /** Code du module dans le cahier des charges. */
    public final String moduleCode;
    /** Vrai si le module est dans le menu latéral de l'accueil. */
    public final boolean onHome;
    /** Onglet de la barre du bas, ou 0 si l'écran s'ouvre par-dessus l'accueil. */
    @IdRes
    public final int tabId;
    @DrawableRes
    public final int iconRes;
    @StringRes
    public final int titleRes;
    @StringRes
    public final int descriptionRes;

    Destination(String moduleCode, boolean onHome, @IdRes int tabId, @DrawableRes int iconRes,
                @StringRes int titleRes, @StringRes int descriptionRes) {
        this.moduleCode = moduleCode;
        this.onHome = onHome;
        this.tabId = tabId;
        this.iconRes = iconRes;
        this.titleRes = titleRes;
        this.descriptionRes = descriptionRes;
    }

    public Fragment createFragment() {
        switch (this) {
            case PROFILE:
                return new ProfileFragment();
            case HEALTH:
                return new HealthFragment();
            case CARE_JOURNEY:
                return new CareJourneyFragment();
            case CHECKIN:
                return new CheckinFragment();
            case CHECKIN_HISTORY:
                return new CheckinHistoryFragment();
            case FERTILITY:
                return new FertilityFragment();
            case LIBRARY:
                return new LibraryFragment();
            case SHEET:
                return new SheetFragment();
            case DIRECTORY:
                return new DirectoryFragment();
            case SERVICE:
                return new ServiceFragment();
            case MY_DATA:
                return new MyDataFragment();
            case GAME:
                return new GameFragment();
            case COMPANION:
            case CHAT:
                return new ChatFragment();
            case CHAT_HISTORY:
                return new ChatHistoryFragment();
            case ABOUT:
                return new AboutFragment();
            default:
                return ComingSoonFragment.newInstance(this);
        }
    }

    /** Il faut un compte, et en plus le consentement santé pour tout l'espace santé. */
    public boolean isAllowed(@Nullable DemoAccount account) {
        switch (this) {
            case ABOUT:
                return true;
            case HEALTH:
            case CARE_JOURNEY:
            case CHECKIN:
            case CHECKIN_HISTORY:
            case FERTILITY:
                return account != null && account.hasConsent(ConsentType.HEALTH_DATA);
            default:
                return account != null;
        }
    }

    /** Module d'un onglet, ou null pour l'onglet « Accueil ». */
    @Nullable
    public static Destination fromTab(@IdRes int tabId) {
        for (Destination destination : values()) {
            if (destination.tabId != 0 && destination.tabId == tabId) {
                return destination;
            }
        }
        return null;
    }
}
