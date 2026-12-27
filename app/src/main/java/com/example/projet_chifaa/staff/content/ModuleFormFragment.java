package com.example.projet_chifaa.staff.content;

import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.StaffApi;
import com.example.projet_chifaa.library.SheetTopic;
import com.example.projet_chifaa.registration.FormFields;
import com.example.projet_chifaa.registration.RegistrationValidator;
import com.example.projet_chifaa.staff.StaffScreenFragment;
import com.example.projet_chifaa.ui.ApiChoice;
import com.example.projet_chifaa.ui.ChoiceChips;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONException;
import org.json.JSONObject;

/** Ajouter ou modifier un module du jeu. */
public class ModuleFormFragment extends StaffScreenFragment {

    /** null pour un nouveau module. */
    @Nullable
    private String moduleId;
    @Nullable
    private SheetTopic topic;

    public ModuleFormFragment() {
        super(R.layout.fragment_module_form);
    }

    /** @param module module en JSON, déjà chargé par la liste ; null pour un nouveau */
    static ModuleFormFragment open(@Nullable String module) {
        return forItem(new ModuleFormFragment(), module);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TextInputLayout titleLayout = view.findViewById(R.id.layout_module_title);
        CompoundButton active = view.findViewById(R.id.switch_module_active);
        if (item() != null) {
            try {
                JSONObject module = new JSONObject(item());
                moduleId = module.getString("moduleId");
                topic = ApiChoice.find(SheetTopic.values(), module.getString("topic"));
                FormFields.input(titleLayout).setText(module.getString("title"));
                active.setChecked(module.getBoolean("active"));
            } catch (JSONException exception) { throw new IllegalStateException(exception); }
        }
        ChoiceChips.fill(view.findViewById(R.id.group_module_topic), SheetTopic.values(), topic,
                value -> topic = value);
        view.findViewById(R.id.button_save_module).setOnClickListener(button ->
                save(button, titleLayout, active.isChecked()));
    }

    private void save(View button, TextInputLayout titleLayout, boolean active) {
        String title = FormFields.text(titleLayout).trim();
        boolean valid = FormFields.showError(titleLayout,
                title.isEmpty() ? R.string.error_required : RegistrationValidator.OK);
        if (!valid || topic == null) {
            Snackbar.make(requireView(), R.string.module_form_error, Snackbar.LENGTH_LONG).show();
            return;
        }
        JSONObject module = new JSONObject();
        try {
            module.put("title", title);
            module.put("topic", topic.getApiCode());
            module.put("active", active);
        } catch (JSONException exception) { throw new IllegalStateException(exception); }
        send(button, callback -> {
            if (moduleId == null) {
                StaffApi.post("/content/modules", module, callback);
            } else {
                StaffApi.put("/content/modules/" + moduleId, module, callback);
            }
        }, json -> finishWith(R.string.staff_saved));
    }
}
