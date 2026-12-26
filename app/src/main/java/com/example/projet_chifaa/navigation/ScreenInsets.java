package com.example.projet_chifaa.navigation;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Évite que les barres du téléphone et le clavier cachent le contenu. */
public final class ScreenInsets {

    private static final int BARS = WindowInsetsCompat.Type.systemBars()
            | WindowInsetsCompat.Type.displayCutout();

    private ScreenInsets() {
        // Classe utilitaire : pas d'instance.
    }

    /** Marges sur les quatre côtés, clavier compris. */
    public static void applyAll(View root) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(BARS | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }

    /** Remonte un écran placé au-dessus de la barre de navigation quand le clavier s'ouvre. */
    public static void applyKeyboard(View view) {
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            int[] position = new int[2];
            v.getLocationInWindow(position);
            int spaceBelow = v.getRootView().getHeight() - position[1] - v.getHeight();
            int keyboard = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
            v.setPadding(0, 0, 0, keyboard == 0 ? 0 : Math.max(0, keyboard - spaceBelow));
            return insets;
        });
    }

    /** Sans marge en bas : la barre de navigation de l'application s'en occupe. */
    public static void applyExceptBottom(View root) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(BARS);
            v.setPadding(bars.left, bars.top, bars.right, 0);
            return insets;
        });
    }
}
