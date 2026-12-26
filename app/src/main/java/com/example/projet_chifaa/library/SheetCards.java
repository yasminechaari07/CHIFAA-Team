package com.example.projet_chifaa.library;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.navigation.AppLanguage;
import com.example.projet_chifaa.navigation.Destination;
import com.example.projet_chifaa.navigation.DetailActivity;
import com.example.projet_chifaa.session.DemoAccount;
import com.example.projet_chifaa.session.DemoSession;

import java.time.LocalDate;
import java.util.List;

/** Cartes de fiches : bibliothèque et fertilité. */
public final class SheetCards {

    private SheetCards() {
        // Classe utilitaire : pas d'instance.
    }

    /** Remplace les cartes affichées. */
    public static void show(ViewGroup list, List<Sheet> sheets) {
        Context context = list.getContext();
        DemoAccount account = DemoSession.getAccount();
        OfflineSheets copies = account == null ? null : OfflineSheets.of(context, account);
        list.removeAllViews();
        for (Sheet sheet : sheets) {
            View card = LayoutInflater.from(context).inflate(R.layout.item_sheet, list, false);
            ((TextView) card.findViewById(R.id.text_sheet_title)).setText(sheet.title);
            ((TextView) card.findViewById(R.id.text_sheet_info)).setText(
                    info(context, sheet));
            card.findViewById(R.id.text_sheet_fictional)
                    .setVisibility(sheet.fictional ? View.VISIBLE : View.GONE);
            boolean offline = copies != null && copies.find(sheet.id, LocalDate.now()) != null;
            card.findViewById(R.id.text_sheet_offline)
                    .setVisibility(offline ? View.VISIBLE : View.GONE);
            card.setOnClickListener(v ->
                    DetailActivity.open(context, Destination.SHEET, sheet.id));
            list.addView(card);
        }
    }

    /** « Sujet · Langue », sans le sujet si l'app ne le connaît pas. */
    static String info(Context context, Sheet sheet) {
        String language = sheet.language == null ? ""
                : context.getString(sheet.language.getLabelRes());
        return sheet.topic == null ? language : context.getString(R.string.sheet_info,
                context.getString(sheet.topic.getLabelRes()), language);
    }

    /** Langue des fiches qui correspond à la langue de l'interface. */
    public static SheetLanguage interfaceLanguage(Context context) {
        return AppLanguage.isArabic(context)
                ? SheetLanguage.STANDARD_ARABIC : SheetLanguage.FRENCH;
    }
}
