package com.example.projet_chifaa.staff.data;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.StaffApi;
import com.example.projet_chifaa.registration.FormFields;
import com.example.projet_chifaa.registration.RegistrationValidator;
import com.example.projet_chifaa.staff.StaffScreenFragment;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONException;
import org.json.JSONObject;

/** Une identité : déchiffrée seulement sur demande (accès noté dans le journal), puis rectifiable. */
public class IdentityFragment extends StaffScreenFragment {

    private TextInputLayout phoneLayout;
    private TextInputLayout nicknameLayout;

    public IdentityFragment() {
        super(R.layout.fragment_identity);
    }

    static IdentityFragment open(String identityId) {
        return forItem(new IdentityFragment(), identityId);
    }

    private String path() {
        return "/data/identities/" + item();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        phoneLayout = view.findViewById(R.id.layout_identity_phone);
        nicknameLayout = view.findViewById(R.id.layout_identity_nickname);
        View showButton = view.findViewById(R.id.button_show_identity);
        showButton.setOnClickListener(v -> load(path(), json -> {
            JSONObject identity = new JSONObject(json);
            FormFields.input(phoneLayout).setText(identity.getString("phone"));
            FormFields.input(nicknameLayout).setText(identity.getString("nickname"));
            showButton.setVisibility(View.GONE);
            view.findViewById(R.id.group_identity).setVisibility(View.VISIBLE);
        }));
        view.findViewById(R.id.button_save_identity).setOnClickListener(this::save);
    }

    private void save(View button) {
        String phone = FormFields.text(phoneLayout).trim();
        // Le numéro est modifié tel quel : il doit être au format international.
        boolean valid = FormFields.showError(phoneLayout, phone.matches("\\+[0-9]{8,15}")
                ? RegistrationValidator.OK : R.string.identity_phone_error)
                & FormFields.showError(nicknameLayout,
                RegistrationValidator.validateNickname(FormFields.text(nicknameLayout)));
        if (!valid) {
            return;
        }
        confirm(R.string.identity_question, R.string.identity_question_details, () -> {
            JSONObject identity = new JSONObject();
            try {
                identity.put("phone", phone);
                identity.put("nickname", FormFields.text(nicknameLayout).trim());
            } catch (JSONException exception) { throw new IllegalStateException(exception); }
            send(button, callback -> StaffApi.put(path(), identity, callback),
                    json -> finishWith(R.string.staff_saved));
        });
    }
}
