package com.example.projet_chifaa.companion;

import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

/** Conversation affichée. Elle reste en place quand on change d'onglet. */
public class ChatViewModel extends ViewModel {

    /** null tant que le serveur n'a pas ouvert la conversation. */
    @Nullable
    String sessionId;
    /** Avis envoyé par le serveur à l'ouverture ; null pour une ancienne conversation. */
    @Nullable
    String privacyNotice;
}
