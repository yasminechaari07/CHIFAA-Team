package com.example.projet_chifaa.auth;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.ChifaaApi;
import com.example.projet_chifaa.api.LocalNetworkAccess;
import com.example.projet_chifaa.api.StaffApi;
import com.example.projet_chifaa.navigation.ScreenInsets;
import com.example.projet_chifaa.registration.FormFields;
import com.example.projet_chifaa.registration.RegistrationActivity;
import com.example.projet_chifaa.registration.RegistrationValidator;
import com.example.projet_chifaa.session.StaffAccount;
import com.example.projet_chifaa.session.StaffSession;
import com.example.projet_chifaa.staff.StaffRole;
import com.example.projet_chifaa.ui.ApiChoice;
import com.example.projet_chifaa.ui.UserBackground;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * B1 : connexion commune à tous les rôles.
 *
 * <ul>
 *   <li>Équipe : identifiant et mot de passe, puis ouverture de l'espace du rôle.</li>
 *   <li>Utilisatrice : son numéro de téléphone. Elle n'a pas de mot de passe : un code
 *       SMS lui est envoyé (voir {@link RegistrationActivity}).</li>
 * </ul>
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputLayout loginLayout;
    private TextInputLayout passwordLayout;
    private Button loginButton;
    private View progress;

    /** Permission demandée par Android 17 pour joindre le backend local. */
    private final ActivityResultLauncher<String> askLocalNetwork =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    submit();
                } else {
                    showError(R.string.staff_error_local_network);
                }
            });

    public static void open(Context context) {
        context.startActivity(new Intent(context, LoginActivity.class));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        UserBackground.apply(this);
        setContentView(R.layout.activity_login);
        ScreenInsets.applyAll(findViewById(R.id.login_root));
        ((MaterialToolbar) findViewById(R.id.toolbar)).setNavigationOnClickListener(v ->
                getOnBackPressedDispatcher().onBackPressed());

        loginLayout = findViewById(R.id.layout_login);
        passwordLayout = findViewById(R.id.layout_password);
        loginButton = findViewById(R.id.button_sign_in);
        progress = findViewById(R.id.progress_login);
        loginButton.setOnClickListener(v -> submit());
        FormFields.onDone(passwordLayout, this::submit);
        FormFields.onDone(loginLayout, () -> {
            if (isPhone()) {
                submit();
            } else {
                passwordLayout.requestFocus();
            }
        });
    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        // Après la restauration du texte, sinon elle effacerait l'erreur affichée.
        FormFields.clearErrorWhileTyping(loginLayout);
        FormFields.clearErrorWhileTyping(passwordLayout);
        FormFields.input(loginLayout).addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable text) {
                adaptToAccount();
            }
        });
        adaptToAccount();
    }

    private boolean isPhone() {
        return RegistrationValidator.looksLikePhone(FormFields.text(loginLayout));
    }

    /** Un numéro de téléphone : pas de mot de passe, un code SMS à la place. */
    private void adaptToAccount() {
        passwordLayout.setVisibility(isPhone() ? View.GONE : View.VISIBLE);
        loginButton.setText(isPhone() ? R.string.action_receive_code : R.string.action_sign_in);
    }

    private void submit() {
        if (!loginButton.isEnabled()) {
            return; // Connexion déjà en cours.
        }
        String login = FormFields.text(loginLayout).trim();
        if (isPhone()) {
            if (FormFields.showError(loginLayout, RegistrationValidator.validatePhone(login))) {
                RegistrationActivity.openLogin(this, login);
            }
            return;
        }
        String password = FormFields.text(passwordLayout);
        // L'opérateur & (et non &&) vérifie les deux champs, pour montrer toutes les erreurs.
        boolean valid = FormFields.showError(loginLayout, required(login))
                & FormFields.showError(passwordLayout, required(password));
        if (!valid) {
            return;
        }
        if (LocalNetworkAccess.mustAsk(this)) {
            askLocalNetwork.launch(LocalNetworkAccess.PERMISSION);
            return;
        }
        loginStaff(login, password);
    }

    @StringRes
    private static int required(String value) {
        return value.isEmpty() ? R.string.error_required : RegistrationValidator.OK;
    }

    private void loginStaff(String login, String password) {
        setLoading(true);
        StaffApi.login(login, password, (json, error) -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            setLoading(false);
            if (error != null) {
                showError(messageOf(ChifaaApi.statusOf(error)));
                return;
            }
            try {
                JSONObject response = new JSONObject(json);
                StaffRole role = ApiChoice.find(StaffRole.values(), response.getString("role"));
                if (role == null) {
                    showError(R.string.staff_error_no_space);
                    return;
                }
                StaffSession.open(new StaffAccount(response.getString("staffId"), role,
                        response.getString("accessToken")));
                role.open(this);
            } catch (JSONException exception) { throw new IllegalStateException(exception); }
        });
    }

    @StringRes
    private static int messageOf(int status) {
        switch (status) {
            case 400:
            case 401: return R.string.login_error_credentials;
            case 403: return R.string.staff_error_no_space;
            case 429: return R.string.login_error_too_many;
            default: return R.string.error_api_unreachable;
        }
    }

    private void showError(@StringRes int message) {
        passwordLayout.setError(getString(message));
    }

    private void setLoading(boolean loading) {
        loginButton.setEnabled(!loading);
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}
