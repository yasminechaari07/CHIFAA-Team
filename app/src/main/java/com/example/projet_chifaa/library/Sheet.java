package com.example.projet_chifaa.library;

import androidx.annotation.Nullable;

import com.example.projet_chifaa.ui.ApiChoice;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Fiche d'information reçue du serveur, qui n'envoie que des fiches approuvées et non expirées.
 * Dans la liste, seuls id, title, topic, language et fictional sont remplis.
 */
public class Sheet {
    public final String id;
    public final String title;
    /** null si l'app ne connaît pas ce sujet. */
    @Nullable
    public final SheetTopic topic;
    @Nullable
    public final SheetLanguage language;
    /** Vrai : « Contenu fictif – non validé » doit être affiché. */
    public final boolean fictional;

    @Nullable
    public final String text;
    @Nullable
    public final String source;
    @Nullable
    public final String version;
    @Nullable
    public final EvidenceLevel evidence;
    @Nullable
    public final LocalDate reviewDate;
    /** null = sans date d'expiration. */
    @Nullable
    public final LocalDate expiryDate;

    private Sheet(JSONObject json) throws JSONException {
        id = json.getString("contentId");
        title = json.getString("title");
        topic = ApiChoice.find(SheetTopic.values(), text(json, "topic"));
        language = ApiChoice.find(SheetLanguage.values(), text(json, "language"));
        // Sans information contraire, une fiche est présentée comme fictive.
        fictional = json.optBoolean("fictional", true);
        text = text(json, "contentText");
        source = text(json, "sourceReference");
        version = text(json, "contentVersion");
        evidence = ApiChoice.find(EvidenceLevel.values(), text(json, "evidenceLevel"));
        reviewDate = date(json, "reviewDate");
        expiryDate = date(json, "expiryDate");
    }

    static Sheet fromJson(String json) throws JSONException {
        return new Sheet(new JSONObject(json));
    }

    public static List<Sheet> listFromJson(String json) throws JSONException {
        JSONArray array = new JSONArray(json);
        List<Sheet> sheets = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            sheets.add(new Sheet(array.getJSONObject(i)));
        }
        return sheets;
    }

    @Nullable
    private static String text(JSONObject json, String key) throws JSONException {
        return json.isNull(key) ? null : json.getString(key);
    }

    @Nullable
    private static LocalDate date(JSONObject json, String key) throws JSONException {
        String value = text(json, key);
        return value == null ? null : LocalDate.parse(value);
    }
}
