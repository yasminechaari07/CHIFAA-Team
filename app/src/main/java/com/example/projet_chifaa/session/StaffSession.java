package com.example.projet_chifaa.session;

import androidx.annotation.Nullable;

/** Membre de l'équipe connecté, en mémoire seulement : il se reconnecte à chaque ouverture. */
public final class StaffSession {

    @Nullable
    private static StaffAccount account;

    private StaffSession() {
        // Classe utilitaire : pas d'instance.
    }

    @Nullable
    public static StaffAccount getAccount() {
        return account;
    }

    /** Une seule personne connectée à la fois : la session d'une utilisatrice est fermée. */
    public static void open(StaffAccount newAccount) {
        DemoSession.close();
        account = newAccount;
    }

    public static void close() {
        account = null;
    }
}
