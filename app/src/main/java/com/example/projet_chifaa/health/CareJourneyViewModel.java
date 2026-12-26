package com.example.projet_chifaa.health;

import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

/** Réponses en cours de modification : elles survivent à une rotation. */
public class CareJourneyViewModel extends ViewModel {

    /** null tant que le parcours n'a pas été chargé depuis le serveur. */
    @Nullable
    private CareJourney saved;
    @Nullable
    private CareJourney draft;

    void load(CareJourney fromServer) {
        saved = fromServer;
        draft = fromServer.copy();
    }

    @Nullable
    CareJourney getDraft() {
        return draft;
    }

    boolean hasUnsavedChanges() {
        return draft != null && !draft.sameAs(saved);
    }

    /** À appeler avec les réponses envoyées, une fois acceptées par le serveur. */
    void markSaved(CareJourney sent) {
        saved = sent;
    }
}
