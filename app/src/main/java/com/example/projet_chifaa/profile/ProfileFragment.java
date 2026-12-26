package com.example.projet_chifaa.profile;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.ChifaaApi;
import com.example.projet_chifaa.navigation.AppLanguage;
import com.example.projet_chifaa.registration.ConsentType;
import com.example.projet_chifaa.registration.RegistrationActivity;
import com.example.projet_chifaa.registration.RegistrationViewModel;
import com.example.projet_chifaa.session.DemoAccount;
import com.example.projet_chifaa.session.DemoSession;
import com.example.projet_chifaa.ui.ChoiceChips;
import com.example.projet_chifaa.ui.LeaveConfirmation;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.Collator;
import java.util.Arrays;
import java.util.Comparator;

/**
 * M2 : langue de l'interface, tranche d'âge, gouvernorat et langue préférée.
 *
 * <p>Deux usages : dernière étape de l'inscription (le compte est créé à la validation),
 * ou modification du profil depuis l'accueil.</p>
 */
public class ProfileFragment extends Fragment {

    private static final String ARG_REGISTRATION = "registration";

    private ProfileViewModel viewModel;
    private View ageError;
    private TextInputLayout governorateLayout;
    private View languageError;
    private Button saveButton;
    private View saveProgress;
    @Nullable
    private LeaveConfirmation confirmBeforeLeaving;

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    /** Étape profil de l'inscription, affichée avant la création du compte. */
    public static ProfileFragment forRegistration() {
        Bundle args = new Bundle();
        args.putBoolean(ARG_REGISTRATION, true);
        ProfileFragment fragment = new ProfileFragment();
        fragment.setArguments(args);
        return fragment;
    }

    private boolean isRegistration() {
        return getArguments() != null && getArguments().getBoolean(ARG_REGISTRATION);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        UserProfile current;
        if (isRegistration()) {
            current = registrationModel().getProfile();
        } else {
            DemoAccount account = DemoSession.getAccount();
            if (account == null) {
                return; // L'activité est en train de revenir à l'écran de bienvenue.
            }
            current = account.getProfile();
        }
        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        viewModel.load(current);

        ageError = view.findViewById(R.id.text_age_error);
        governorateLayout = view.findViewById(R.id.layout_governorate);
        languageError = view.findViewById(R.id.text_language_error);
        saveButton = view.findViewById(R.id.button_save_profile);
        saveProgress = view.findViewById(R.id.progress_save);

        setUpInterfaceLanguage(view.findViewById(R.id.group_interface_language));
        ChoiceChips.fill(view.findViewById(R.id.group_age_band), AgeBand.values(),
                viewModel.ageBand, value -> {
                    viewModel.ageBand = value;
                    ageError.setVisibility(View.GONE);
                    updateBackConfirmation();
                });
        setUpGovernorates(view.findViewById(R.id.input_governorate));
        ChoiceChips.fill(view.findViewById(R.id.group_preferred_language),
                PreferredLanguage.values(), viewModel.preferredLanguage, value -> {
                    viewModel.preferredLanguage = value;
                    languageError.setVisibility(View.GONE);
                    updateBackConfirmation();
                });

        if (isRegistration()) {
            // « Retour » ramène simplement à l'étape précédente : pas de confirmation.
            saveButton.setText(R.string.action_create_account);
            saveButton.setOnClickListener(v -> createAccount());
        } else {
            saveButton.setOnClickListener(v -> save());
            confirmBeforeLeaving = LeaveConfirmation.attachTo(this);
            updateBackConfirmation();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (isRegistration()) {
            ((RegistrationActivity) requireActivity()).showProfileStep();
        }
    }

    private RegistrationViewModel registrationModel() {
        return new ViewModelProvider(requireActivity()).get(RegistrationViewModel.class);
    }

    /** S'applique tout de suite : Android recrée l'écran dans la nouvelle langue. */
    private void setUpInterfaceLanguage(MaterialButtonToggleGroup group) {
        group.check(AppLanguage.isArabic(requireContext())
                ? R.id.button_interface_arabic : R.id.button_interface_french);
        group.addOnButtonCheckedListener((g, buttonId, checked) -> {
            if (checked) {
                AppLanguage.set(buttonId == R.id.button_interface_arabic
                        ? AppLanguage.ARABIC : AppLanguage.FRENCH);
            }
        });
    }

    private void setUpGovernorates(MaterialAutoCompleteTextView input) {
        // Ordre alphabétique de la langue affichée.
        Collator collator = Collator.getInstance(
                getResources().getConfiguration().getLocales().get(0));
        Governorate[] sorted = Governorate.values();
        Arrays.sort(sorted, Comparator.comparing(g -> getString(g.getLabelRes()), collator));

        input.setSimpleItems(Arrays.stream(sorted)
                .map(g -> getString(g.getLabelRes())).toArray(String[]::new));
        if (viewModel.governorate != null) {
            input.setText(getString(viewModel.governorate.getLabelRes()), false);
        }
        input.setOnItemClickListener((parent, item, position, id) -> {
            viewModel.governorate = sorted[position];
            governorateLayout.setError(null);
            updateBackConfirmation();
        });
    }

    /** Inscription : le compte est créé dans la base seulement maintenant, profil compris. */
    private void createAccount() {
        if (!viewModel.isComplete()) {
            showMissingAnswers();
            return;
        }
        RegistrationViewModel registration = registrationModel();
        registration.setProfile(viewModel.save());
        DemoAccount account = registration.createAccount();
        setSaving(true);
        // Une seule requête : le serveur crée users, identities et consents ensemble.
        ChifaaApi.register(registration.getPhone(), registration.getVerificationToken(),
                registration.getNickname(),
                account.getProfile(), ConsentType.TEXT_VERSION,
                account.hasConsent(ConsentType.SERVICE),
                account.hasConsent(ConsentType.HEALTH_DATA),
                account.hasConsent(ConsentType.SURVEY), (json, error) -> {
            if (!isAdded()) return;
            setSaving(false);
            if (error != null) {
                int status = ChifaaApi.statusOf(error);
                Snackbar.make(requireView(), status == 409 ? R.string.error_phone_already_registered
                        // 403 : jeton de vérification expiré (plus de 15 minutes) ou déjà utilisé.
                        : status == 403 ? R.string.error_verification_expired
                        : R.string.error_api_unreachable, Snackbar.LENGTH_LONG).show();
                return;
            }
            try {
                JSONObject response = new JSONObject(json);
                account.setUserPid(response.getString("userPid"));
                account.setAccessToken(response.getString("accessToken"));
            } catch (JSONException exception) { throw new IllegalStateException(exception); }
            ((RegistrationActivity) requireActivity()).onAccountCreated(account);
        });
    }

    /** Accueil : met à jour le profil du compte déjà créé. */
    private void save() {
        DemoAccount account = DemoSession.getAccount();
        if (account == null) {
            return;
        }
        if (!viewModel.isComplete()) {
            showMissingAnswers();
            return;
        }
        UserProfile profile = new UserProfile(viewModel.ageBand, viewModel.governorate,
                viewModel.preferredLanguage);
        setSaving(true);
        // POST si le compte n'est pas encore dans la base, PUT sinon.
        ChifaaApi.saveUser(account.getUserPid(), profile, (userPid, error) -> {
            if (!isAdded()) return;
            setSaving(false);
            if (error != null) {
                Snackbar.make(requireView(), R.string.error_api_unreachable, Snackbar.LENGTH_LONG).show();
                return;
            }
            account.setUserPid(userPid);
            account.setProfile(viewModel.save());
            updateBackConfirmation();
            Snackbar.make(requireView(), R.string.profile_saved, Snackbar.LENGTH_LONG).show();
        });
    }

    private void setSaving(boolean saving) {
        saveButton.setEnabled(!saving);
        saveProgress.setVisibility(saving ? View.VISIBLE : View.GONE);
    }

    private void showMissingAnswers() {
        boolean noAge = viewModel.ageBand == null;
        boolean noGovernorate = viewModel.governorate == null;
        boolean noLanguage = viewModel.preferredLanguage == null;
        ageError.setVisibility(noAge ? View.VISIBLE : View.GONE);
        governorateLayout.setError(
                noGovernorate ? getString(R.string.error_choice_required) : null);
        languageError.setVisibility(noLanguage ? View.VISIBLE : View.GONE);

        // On remonte au titre de la première question sans réponse.
        int first = noAge ? R.id.text_age_heading
                : noGovernorate ? R.id.text_governorate_heading : R.id.text_language_heading;
        NestedScrollView scroll = (NestedScrollView) requireView();
        scroll.post(() -> scroll.smoothScrollTo(0, scroll.findViewById(first).getTop()));
    }

    private void updateBackConfirmation() {
        if (confirmBeforeLeaving != null) {
            confirmBeforeLeaving.setEnabled(viewModel.hasUnsavedChanges());
        }
    }
}
