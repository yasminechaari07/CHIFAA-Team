package com.example.projet_chifaa.companion;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Message d'une conversation, reçu du serveur. */
class ChatMessage {
    final String id;
    /** Vrai si l'utilisatrice l'a écrit ; sinon, c'est une réponse. */
    final boolean fromUser;
    final String text;
    /** Fiche à ouvrir, ou null. */
    @Nullable
    final String sheetId;
    final boolean directorySuggested;
    /** De 1 à 5 ; 0 = pas encore notée. */
    final int rating;

    private ChatMessage(JSONObject json) throws JSONException {
        id = json.getString("messageId");
        fromUser = "User".equals(json.getString("senderRole"));
        text = json.getString("messageText");
        sheetId = json.isNull("contentId") ? null : json.getString("contentId");
        directorySuggested = json.optBoolean("directorySuggested");
        rating = json.optInt("userFeedback", 0);
    }

    static List<ChatMessage> listFromJson(String json) throws JSONException {
        JSONArray array = new JSONArray(json);
        List<ChatMessage> messages = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            messages.add(new ChatMessage(array.getJSONObject(i)));
        }
        return messages;
    }
}
