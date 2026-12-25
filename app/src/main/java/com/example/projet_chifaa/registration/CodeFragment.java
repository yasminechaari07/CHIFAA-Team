package com.example.projet_chifaa.registration;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.ChifaaApi;
import com.example.projet_chifaa.session.DemoSession;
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
        RegistrationViewModel model = new androidx.lifecycle.ViewModelProvider(requireActivity())
                .get(RegistrationViewModel.class);
        String demoCode = model.getDemoCode();
        TextView notice = view.findViewById(R.id.text_code_notice);
        if (demoCode == null || demoCode.isEmpty()) {
            notice.setText(R.string.code_demo_notice_hidden);
        } else {
            notice.setText(getString(R.string.code_demo_notice, demoCode));
        }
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
                RegistrationViewModel model = new androidx.lifecycle.ViewModelProvider(requireActivity())
                        .get(RegistrationViewModel.class);
                if (model.getDemoCode() != null
                        && !model.getDemoCode().equals(FormFields.text(codeLayout))) {
                    codeLayout.setError(getString(R.string.error_code));
                    return;
                }
                activity.onCodeConfirmed();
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
}
