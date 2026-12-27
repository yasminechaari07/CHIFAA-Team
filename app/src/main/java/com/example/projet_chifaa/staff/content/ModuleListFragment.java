package com.example.projet_chifaa.staff.content;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.library.SheetTopic;
import com.example.projet_chifaa.staff.StaffCard;
import com.example.projet_chifaa.staff.StaffListFragment;
import com.example.projet_chifaa.staff.label.Labels;

import org.json.JSONException;
import org.json.JSONObject;

/** Modules du jeu, actifs ou cachés aux utilisatrices. */
public class ModuleListFragment extends StaffListFragment {

    public ModuleListFragment() {
        super(R.string.staff_modules_title);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        showAddButton(R.string.action_add_module,
                () -> staffActivity().openScreen(ModuleFormFragment.open(null)));
    }

    @Override
    protected String path() {
        return "/content/modules";
    }

    @Override
    protected void bind(JSONObject item, StaffCard card) throws JSONException {
        boolean active = item.getBoolean("active");
        card.title(item.getString("title"))
                .info(getString(R.string.sheet_info, item.getString("moduleId"),
                        Labels.of(requireContext(), SheetTopic.values(), item.getString("topic"))))
                .status(active ? getString(R.string.module_active) : null)
                .alert(active ? null : getString(R.string.module_hidden))
                .onTap(() -> staffActivity().openScreen(ModuleFormFragment.open(item.toString())));
    }
}
