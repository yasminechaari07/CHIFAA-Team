package com.example.projet_chifaa.home;

import java.time.LocalDate;

/** Choix du message du jour : le même toute la journée, un autre le lendemain. */
public final class DailyMessage {

    private DailyMessage() {
        // Classe utilitaire : pas d'instance.
    }

    /** Les messages passent à tour de rôle, sans rien enregistrer sur le téléphone. */
    public static String of(LocalDate day, String[] messages) {
        return messages[(int) Math.floorMod(day.toEpochDay(), (long) messages.length)];
    }
}
