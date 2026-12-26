package com.example.projet_chifaa.health;

import com.example.projet_chifaa.ui.ApiChoice;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** Bilan daté. Une liste vide signifie qu'aucun effet n'a été ressenti. */
public class Checkin {
    public final LocalDate date;
    public final Set<SideEffect> effects;

    public Checkin(LocalDate date, Collection<SideEffect> effects) {
        Set<SideEffect> copy = EnumSet.noneOf(SideEffect.class);
        copy.addAll(effects);
        this.date = date;
        this.effects = Collections.unmodifiableSet(copy);
    }

    /** Bilan envoyé au serveur. */
    JSONObject toJson() throws JSONException {
        JSONArray codes = new JSONArray();
        for (SideEffect effect : effects) {
            codes.put(effect.getApiCode());
        }
        return new JSONObject().put("checkinDate", date.toString()).put("sideEffects", codes);
    }

    /** Historique reçu du serveur, dans le même ordre. */
    static List<Checkin> listFromJson(JSONArray json) throws JSONException {
        List<Checkin> checkins = new ArrayList<>();
        for (int i = 0; i < json.length(); i++) {
            JSONObject item = json.getJSONObject(i);
            JSONArray codes = item.getJSONArray("sideEffects");
            Set<SideEffect> effects = EnumSet.noneOf(SideEffect.class);
            for (int j = 0; j < codes.length(); j++) {
                SideEffect effect = ApiChoice.find(SideEffect.values(), codes.getString(j));
                if (effect != null) {
                    effects.add(effect);
                }
            }
            checkins.add(new Checkin(LocalDate.parse(item.getString("checkinDate")), effects));
        }
        return checkins;
    }
}
