package com.example.projet_chifaa.registration;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.ChifaaApi;
import com.example.projet_chifaa.api.LocalNetworkAccess;
import com.google.android.material.textfield.TextInputLayout;

/** Numéro de téléphone, et surnom facultatif pendant l'inscription. */
public class PhoneFragment extends Fragment {

    private TextInputLayout phoneLayout;
    private TextInputLayout nicknameLayout;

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
        RegistrationActivity activity = (RegistrationActivity) requireActivity();
        activity.showStepFromEnd(1);
        String phone = activity.takePhone();
        if (phone != null) {
            // Numéro déjà saisi dans l'écran de connexion : le code est demandé tout de suite.
            FormFields.input(phoneLayout).setText(phone);
            submit();
        }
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
        RegistrationViewModel model = new ViewModelProvider(requireActivity()).get(RegistrationViewModel.class);
        // Chiffres arabes (٠١٢...) convertis en 0-9, séparateurs retirés : même règle que la validation.
        String phone = RegistrationValidator.normalizeNumber(FormFields.text(phoneLayout));
        if (!phone.startsWith("+")) phone = phone.startsWith("0") ? "+216" + phone.substring(1) : "+216" + phone;
        model.setPhone(phone);
        model.setNickname(FormFields.text(nicknameLayout));
        if (LocalNetworkAccess.mustAsk(requireContext())) {
            // Android 17 : sans cette permission, le backend local est injoignable.
            askLocalNetwork.launch(LocalNetworkAccess.PERMISSION);
            return;
        }
        requestCode(model.getPhone());
    }

    /** Réponse à la demande de permission : on reprend l'envoi du code si elle est accordée. */
    private final ActivityResultLauncher<String> askLocalNetwork =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (!isAdded()) return;
                if (granted) {
                    requestCode(new ViewModelProvider(requireActivity())
                            .get(RegistrationViewModel.class).getPhone());
                } else {
                    phoneLayout.setError(getString(R.string.error_local_network_denied));
                }
            });

    private void requestCode(String phone) {
        View button = requireView().findViewById(R.id.button_receive_code);
        if (!button.isEnabled()) return; // Demande déjà en cours (touche « OK » du clavier).
        button.setEnabled(false);
        // Le serveur envoie le code par SMS à l'émulateur (jamais au numéro saisi).
        ChifaaApi.Callback callback = (expiresIn, error) -> {
            if (!isAdded()) return;
            button.setEnabled(true);
            if (ChifaaApi.statusOf(error) == 404) {
                // Connexion avec un numéro absent de la base : on reste sur cet écran.
                Toast.makeText(requireContext(), R.string.error_no_account, Toast.LENGTH_LONG).show();
                return;
            }
            if (error != null) {
                phoneLayout.setError(getString(ChifaaApi.statusOf(error) == 400
                        ? R.string.error_phone : R.string.error_api_unreachable));
                return;
            }
            if (isResumed() && !getParentFragmentManager().isStateSaved()) {
                ((RegistrationActivity) requireActivity()).onPhoneCompleted();
            }
        };
        if (((RegistrationActivity) requireActivity()).isLogin()) {
            ChifaaApi.requestLoginCode(phone, callback);
        } else {
            ChifaaApi.requestCode(phone, callback);
        }
    }
}
