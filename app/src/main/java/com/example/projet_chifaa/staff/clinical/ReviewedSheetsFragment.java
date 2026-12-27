package com.example.projet_chifaa.staff.clinical;

import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.library.SheetStatus;
import com.example.projet_chifaa.staff.SheetListFragment;
import com.example.projet_chifaa.ui.Choice;

import org.json.JSONObject;

import java.util.List;
import java.util.stream.Collectors;

/** Fiches approuvées ou retirées. */
public class ReviewedSheetsFragment extends SheetListFragment {

    public ReviewedSheetsFragment() {
        super(R.string.staff_reviewed_title);
    }

    @Override
    protected String path() {
        return "/review/sheets";
    }

    @Override
    protected Choice[] filters() {
        return new Choice[] {SheetStatus.APPROVED, SheetStatus.RETIRED};
    }

    @Override
    protected List<JSONObject> arrange(List<JSONObject> items) {
        return items.stream().filter(item -> !matches(item, SheetStatus.DRAFT))
                .collect(Collectors.toList());
    }

    @Override
    protected Fragment openSheet(String contentId) {
        return SheetReviewFragment.open(contentId);
    }
}
