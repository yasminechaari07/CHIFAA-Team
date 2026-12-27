package com.example.projet_chifaa.staff.admin;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.StaffApi;
import com.example.projet_chifaa.registration.FormFields;
import com.example.projet_chifaa.registration.RegistrationValidator;
import com.example.projet_chifaa.session.StaffAccount;
import com.example.projet_chifaa.session.StaffSession;
import com.example.projet_chifaa.staff.StaffRole;
import com.example.projet_chifaa.staff.StaffScreenFragment;
import com.example.projet_chifaa.ui.ApiChoice;
import com.example.projet_chifaa.ui.ChoiceChips;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;

/** Créer ou modifier un compte de l'équipe. Le code (« CT-02 ») est choisi par le serveur et ne change pas. */
public class AccountFormFragment extends StaffScreenFragment {

    /** Mêmes limites que le serveur. */
    private static final int MIN_PASSWORD_LENGTH = 10;
    private static final int MAX_PASSWORD_BYTES = 72;

    /** null pour un nouveau compte. */
    @Nullable
    private String staffId;
    @Nullable
    private StaffRole role;
    private TextInputLayout loginLayout;
    private TextInputLayout passwordLayout;

    public AccountFormFragment() {
        super(R.layout.fragment_account_form);
    }

    /** @param account compte en JSON, déjà chargé par la liste ; null pour un nouveau */
    static AccountFormFragment open(@Nullable String account) {
        return forItem(new AccountFormFragment(), account);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        loginLayout = view.findViewById(R.id.layout_account_login);
        passwordLayout = view.findViewById(R.id.layout_account_password);
        if (item() != null) {
            showAccount(view, item());
        }
        FormFields.clearErrorWhileTyping(loginLayout);
        FormFields.clearErrorWhileTyping(passwordLayout);
        ChoiceChips.fill(view.findViewById(R.id.group_account_role), StaffRole.values(), role,
                value -> role = value);
        view.findViewById(R.id.button_save_account).setOnClickListener(this::save);
    }

    /** Remplit le formulaire avec le compte à modifier. */
    private void showAccount(View view, String json) {
        try {
            JSONObject account = new JSONObject(json);
            staffId = account.getString("staffId");
            role = ApiChoice.find(StaffRole.values(), account.getString("role"));
            FormFields.input(loginLayout).setText(account.getString("login"));
        } catch (JSONException exception) { throw new IllegalStateException(exception); }
        ((TextView) view.findViewById(R.id.text_account_title)).setText(
                getString(R.string.account_edit_title, staffId));
        passwordLayout.setHint(getString(R.string.label_new_password));
        passwordLayout.setHelperText(getString(R.string.account_new_password_helper));
        ((Button) view.findViewById(R.id.button_save_account)).setText(R.string.action_save);
        // Un admin ne change pas son propre rôle : le serveur le refuse aussi.
        StaffAccount me = StaffSession.getAccount();
        if (me != null && me.staffId.equals(staffId)) {
            view.findViewById(R.id.section_account_role).setVisibility(View.GONE);
        }
    }

    private void save(View button) {
        String login = FormFields.text(loginLayout).trim();
        String password = FormFields.text(passwordLayout);
        boolean validLogin = Patterns.EMAIL_ADDRESS.matcher(login).matches();
        boolean keepPassword = staffId != null && password.isEmpty();
        boolean validPassword = keepPassword || !password.trim().isEmpty()
                && password.length() >= MIN_PASSWORD_LENGTH
                && password.getBytes(StandardCharsets.UTF_8).length <= MAX_PASSWORD_BYTES;
        // L'opérateur & (et non &&) vérifie les deux champs, pour montrer toutes les erreurs.
        boolean valid = FormFields.showError(loginLayout,
                validLogin ? RegistrationValidator.OK : R.string.account_login_error)
                & FormFields.showError(passwordLayout,
                validPassword ? RegistrationValidator.OK : R.string.account_password_error);
        if (role == null) {
            Snackbar.make(requireView(), R.string.account_role_error, Snackbar.LENGTH_LONG).show();
            return;
        }
        if (!valid) {
            return;
        }
        JSONObject account = new JSONObject();
        try {
            account.put("login", login);
            account.put("password", password);
            account.put("role", role.getApiCode());
        } catch (JSONException exception) { throw new IllegalStateException(exception); }
        send(button, callback -> {
            if (staffId == null) {
                StaffApi.post("/admin/accounts", account, callback);
            } else {
                StaffApi.put("/admin/accounts/" + staffId, account, callback);
            }
        }, json -> finishWith(staffId == null ? R.string.account_created : R.string.staff_saved));
    }
}
