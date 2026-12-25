package com.example.projet_chifaa.registration;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.ChifaaApi;
import com.google.android.material.textfield.TextInputLayout;

/** Numéro de téléphone, et surnom facultatif pendant l'inscription. */
public class PhoneFragment extends Fragment {

    private TextInputLayout phoneLayout;
    private TextInputLayout nicknameLayout;
    private boolean submitting;

    public PhoneFragment() {
        super(R.layout.fragment_phone);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        phoneLayout = view.findViewById(R.id.layout_phone);
        nicknameLayout = view.findViewById(R.id.layout_nickname);

        boolean login = ((RegistrationActivity) requireActivity()).isLogin();
        ((TextView) view.findViewById(R.id.text_phone_subtitle)).setText(login
                ? R.string.phone_subtitle_login : R.string.phone_subtitle_register);
        nicknameLayout.setVisibility(login ? View.GONE : View.VISIBLE);
        if (login) {
            FormFields.onDone(phoneLayout, this::submit);
        } else {
            FormFields.input(phoneLayout).setImeOptions(EditorInfo.IME_ACTION_NEXT);
            FormFields.onDone(nicknameLayout, this::submit);
        }
        view.findViewById(R.id.button_receive_code).setOnClickListener(v -> submit());
    }

    @Override
    public void onViewStateRestored(@Nullable Bundle savedInstanceState) {
        super.onViewStateRestored(savedInstanceState);
        FormFields.clearErrorWhileTyping(phoneLayout);
        FormFields.clearErrorWhileTyping(nicknameLayout);
    }

    @Override
    public void onResume() {
        super.onResume();
        ((RegistrationActivity) requireActivity()).showStepFromEnd(1);
    }

    private void submit() {
        // L'opérateur & (et non &&) vérifie les deux champs, pour montrer toutes les erreurs.
        boolean valid = FormFields.showError(phoneLayout,
                RegistrationValidator.validatePhone(FormFields.text(phoneLayout)))
                & FormFields.showError(nicknameLayout,
                RegistrationValidator.validateNickname(FormFields.text(nicknameLayout)));
        if (!valid || !isResumed() || getParentFragmentManager().isStateSaved()) {
            return;
        }
        if (submitting) return;
        RegistrationViewModel model = new ViewModelProvider(requireActivity()).get(RegistrationViewModel.class);
        String phone = FormFields.text(phoneLayout).replaceAll("[\\s.()-]", "");
        if (!phone.startsWith("+")) phone = phone.startsWith("0") ? "+216" + phone.substring(1) : "+216" + phone;
        submitting = true;
        View button = requireView().findViewById(R.id.button_receive_code);
        button.setEnabled(false);
        model.setPhone(phone);
        model.setNickname(FormFields.text(nicknameLayout));
        ChifaaApi.requestCode(phone, (code, error) -> {
            submitting = false;
            if (!isAdded()) return;
            button.setEnabled(true);
            if (error != null) {
                phoneLayout.setError(error);
                return;
            }
            model.setDemoCode(code);
            ((RegistrationActivity) requireActivity()).onPhoneCompleted();
        });
    }
}
