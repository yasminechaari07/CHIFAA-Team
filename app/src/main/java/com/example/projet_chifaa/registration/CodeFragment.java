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
import com.google.android.material.textfield.TextInputLayout;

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
            submitting = true;
            View button = requireView().findViewById(R.id.button_confirm_code);
            button.setEnabled(false);
            RegistrationViewModel model = new androidx.lifecycle.ViewModelProvider(requireActivity())
                    .get(RegistrationViewModel.class);
            ChifaaApi.login(model.getPhone(), FormFields.text(codeLayout), (token, error) -> {
                submitting = false;
                if (!isAdded()) return;
                button.setEnabled(true);
                if (error != null) {
                    codeLayout.setError(error);
                    return;
                }
                model.setAccessToken(token);
                activity.onCodeConfirmed(token);
            });
        }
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
