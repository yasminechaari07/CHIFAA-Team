package com.example.projet_chifaa.staff.clinical;

import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.staff.SheetListFragment;

/** Brouillons en attente de validation clinique. */
public class PendingSheetsFragment extends SheetListFragment {

    public PendingSheetsFragment() {
        super(R.string.staff_pending_title);
    }

    @Override
    protected String path() {
        return "/review/sheets?status=Draft";
    }

    @Override
    protected Fragment openSheet(String contentId) {
        return SheetReviewFragment.open(contentId);
    }
}
