package com.example.projet_chifaa.staff.content;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.library.SheetStatus;
import com.example.projet_chifaa.staff.SheetListFragment;
import com.example.projet_chifaa.ui.Choice;

/** B2 : toutes les fiches, avec un filtre pour retrouver les brouillons. */
public class ContentSheetsFragment extends SheetListFragment {

    public ContentSheetsFragment() {
        super(R.string.staff_sheets_title);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        showAddButton(R.string.action_add_sheet, () -> staffActivity().openScreen(openSheet(null)));
    }

    @Override
    protected String path() {
        return "/content/sheets";
    }

    @Override
    protected Choice[] filters() {
        return SheetStatus.values();
    }

    @Override
    protected Fragment openSheet(@Nullable String contentId) {
        return SheetFormFragment.open(contentId);
    }
}
