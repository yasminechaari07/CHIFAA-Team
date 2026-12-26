package com.example.projet_chifaa.registration;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.ChifaaApi;
import com.example.projet_chifaa.session.DemoAccount;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Code de vérification. Aucun SMS n'est envoyé : le code est affiché à l'écran. */
public class CodeFragment extends Fragment {

    private TextInputLayout codeLayout;
    private boolean submitting;

    public CodeFragment() {
        super(R.layout.fragment_code);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        codeLayout = view.findViewById(R.id.layout_code);
        // Le code n'est jamais affiché : il arrive par SMS sur l'émulateur.
        ((TextView) view.findViewById(R.id.text_code_notice)).setText(R.string.code_sent_notice);
        FormFields.onDone(codeLayout, this::submit);
        view.findViewById(R.id.button_confirm_code).setOnClickListener(v -> submit());
    }

    @Override
    public void onViewStateRestored(@Nullable Bundle savedInstanceState) {
        super.onViewStateRestored(savedInstanceState);
        FormFields.clearErrorWhileTyping(codeLayout);
    }

    @Override
    public void onResume() {
        super.onResume();
        ((RegistrationActivity) requireActivity()).showStepFromEnd(0);
    }

    private void submit() {
        boolean valid = FormFields.showError(codeLayout,
                RegistrationValidator.validateCode(FormFields.text(codeLayout)));
        if (valid && !submitting && isResumed() && !getParentFragmentManager().isStateSaved()) {
            RegistrationActivity activity = (RegistrationActivity) requireActivity();
            if (!activity.isLogin()) {
                verifyForRegistration(activity);
                return;
            }
            login(activity);
        }
    }

    /** Connexion : code vérifié, puis lecture du compte avec le jeton reçu. */
    private void login(RegistrationActivity activity) {
        setSubmitting(true);
        RegistrationViewModel model = new androidx.lifecycle.ViewModelProvider(requireActivity())
                .get(RegistrationViewModel.class);
        String code = RegistrationValidator.normalizeNumber(FormFields.text(codeLayout));
        ChifaaApi.login(model.getPhone(), code, (token, error) -> {
            if (!isAdded()) return;
            if (error != null) {
                setSubmitting(false);
                int status = ChifaaApi.statusOf(error);
                codeLayout.setError(getString(status == 404
                        ? R.string.error_no_account : codeErrorMessage(status)));
                return;
            }
            ChifaaApi.loadAccount(token, (json, accountError) -> {
                if (!isAdded()) return;
                setSubmitting(false);
                if (accountError != null) {
                    codeLayout.setError(getString(R.string.error_api_unreachable));
                    return;
                }
                activity.onLoggedIn(readAccount(token, json));
            });
        });
    }

    private void setSubmitting(boolean value) {
        submitting = value;
        requireView().findViewById(R.id.button_confirm_code).setEnabled(!value);
    }

    private static DemoAccount readAccount(String token, String json) {
        try {
            JSONObject response = new JSONObject(json);
            JSONObject user = response.getJSONObject("user");
            JSONArray purposes = response.getJSONArray("consentPurposes");
            List<String> given = new ArrayList<>();
            for (int i = 0; i < purposes.length(); i++) given.add(purposes.getString(i));
            return RegistrationViewModel.existingAccount(user.getString("userPid"), token,
                    user.getString("ageBand"), user.getString("governorate"),
                    user.getString("preferredLanguage"), given);
        } catch (JSONException exception) { throw new IllegalStateException(exception); }
    }

    /** Inscription : le serveur vérifie le code et renvoie un jeton pour créer le compte. */
    private void verifyForRegistration(RegistrationActivity activity) {
        submitting = true;
        View button = requireView().findViewById(R.id.button_confirm_code);
        button.setEnabled(false);
        RegistrationViewModel model = new androidx.lifecycle.ViewModelProvider(requireActivity())
                .get(RegistrationViewModel.class);
        String code = RegistrationValidator.normalizeNumber(FormFields.text(codeLayout));
        ChifaaApi.verifyCode(model.getPhone(), code, (verificationToken, error) -> {
            submitting = false;
            if (!isAdded()) return;
            button.setEnabled(true);
            if (error != null) {
                codeLayout.setError(getString(codeErrorMessage(ChifaaApi.statusOf(error))));
                return;
            }
            model.setVerificationToken(verificationToken);
            if (isResumed() && !getParentFragmentManager().isStateSaved()) {
                activity.onCodeConfirmed();
            }
        });
    }

    @StringRes
    private static int codeErrorMessage(int status) {
        switch (status) {
            case 400: return R.string.error_code;
            case 410: return R.string.error_code_expired;
            case 429: return R.string.error_code_too_many_attempts;
            default: return R.string.error_api_unreachable;
        }
    }
}
