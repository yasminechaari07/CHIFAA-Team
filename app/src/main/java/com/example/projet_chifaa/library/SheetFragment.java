package com.example.projet_chifaa.library;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.ApiErrors;
import com.example.projet_chifaa.api.ChifaaApi;
import com.example.projet_chifaa.navigation.DetailActivity;
import com.example.projet_chifaa.session.DemoAccount;
import com.example.projet_chifaa.session.DemoSession;
import com.example.projet_chifaa.ui.Dates;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONException;

import java.time.LocalDate;

/** Fiche détaillée : texte, source, dates de revue et niveau de preuve. */
public class SheetFragment extends Fragment {

    public SheetFragment() {
        super(R.layout.fragment_sheet);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        DemoAccount account = DemoSession.getAccount();
        if (account == null) {
            return; // L'activité est en train de revenir à l'écran de bienvenue.
        }
        load(account, requireArguments().getString(DetailActivity.ARG_ITEM_ID, ""));
    }

    private void load(DemoAccount account, String contentId) {
        OfflineSheets copies = OfflineSheets.of(requireContext(), account);
        View progress = requireView().findViewById(R.id.progress_sheet);
        progress.setVisibility(View.VISIBLE);
        ChifaaApi.loadSheet(account.getAccessToken(), contentId, (json, error) -> {
            if (error == null) {
                copies.save(contentId, json);
            } else if (ChifaaApi.statusOf(error) == 404) {
                copies.remove(contentId); // Fiche retirée ou expirée entre-temps.
            }
            if (getView() == null) return;
            progress.setVisibility(View.GONE);
            if (ChifaaApi.statusOf(error) == 404) {
                Toast.makeText(requireContext(), R.string.error_sheet_unavailable,
                        Toast.LENGTH_LONG).show();
                requireActivity().finish();
                return;
            }
            Sheet copy = ChifaaApi.isOffline(error)
                    ? copies.find(contentId, LocalDate.now()) : null;
            if (copy != null) {
                show(copy);
                Snackbar.make(requireView(), R.string.offline_copies, Snackbar.LENGTH_LONG).show();
                return;
            }
            if (error != null) {
                Snackbar.make(requireView(), ApiErrors.messageOf(error),
                                Snackbar.LENGTH_INDEFINITE)
                        .setAction(R.string.action_retry, v -> load(account, contentId)).show();
                return;
            }
            try {
                show(Sheet.fromJson(json));
            } catch (JSONException exception) { throw new IllegalStateException(exception); }
        });
    }

    private void show(Sheet sheet) {
        View view = requireView();
        view.findViewById(R.id.scroll_sheet).setVisibility(View.VISIBLE);
        view.findViewById(R.id.text_fictional).setVisibility(
                sheet.fictional ? View.VISIBLE : View.GONE);
        // Le texte suit le sens de SA langue, même si l'interface est dans l'autre.
        view.findViewById(R.id.sheet_content).setLayoutDirection(
                sheet.language == SheetLanguage.FRENCH
                        ? View.LAYOUT_DIRECTION_LTR : View.LAYOUT_DIRECTION_RTL);
        setText(view, R.id.text_title, sheet.title);
        setText(view, R.id.text_body, sheet.text);

        setText(view, R.id.text_info, SheetCards.info(requireContext(), sheet));
        setText(view, R.id.text_source, sheet.source);
        setText(view, R.id.text_review_date, dateText(sheet.reviewDate));
        setText(view, R.id.text_expiry_date, dateText(sheet.expiryDate));
        setText(view, R.id.text_evidence, getString(sheet.evidence == null
                ? R.string.not_specified : sheet.evidence.getLabelRes()));
        setText(view, R.id.text_reference, getString(R.string.sheet_reference,
                sheet.id, sheet.version));
    }

    private String dateText(@Nullable LocalDate date) {
        return date == null ? getString(R.string.not_specified)
                : Dates.full(requireContext(), date);
    }

    private static void setText(View root, @IdRes int id, String text) {
        ((TextView) root.findViewById(id)).setText(text);
    }
}
