package com.example.projet_chifaa.health;

import static org.junit.Assert.assertEquals;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Bilan envoyé au serveur. Réponses fictives. */
public class CheckinTest {

    @Test
    public void dateAndEffectsAreSentWithTheirCodes() throws Exception {
        JSONObject json = new Checkin(LocalDate.of(2026, 1, 5),
                Arrays.asList(SideEffect.FATIGUE, SideEffect.PAIN)).toJson();
        assertEquals("2026-01-05", json.getString("checkinDate"));
        assertEquals(2, json.getJSONArray("sideEffects").length());
        assertEquals(SideEffect.FATIGUE.getApiCode(), json.getJSONArray("sideEffects").getString(0));
    }

    @Test
    public void noEffectIsSentAsAnEmptyList() throws Exception {
        JSONObject json = new Checkin(LocalDate.of(2026, 1, 5), Collections.emptyList()).toJson();
        assertEquals(0, json.getJSONArray("sideEffects").length());
    }

    @Test
    public void historyIsReadInTheSameOrder() throws Exception {
        Checkin first = new Checkin(LocalDate.of(2026, 1, 5), Collections.emptyList());
        Checkin second = new Checkin(LocalDate.of(2026, 2, 5),
                Arrays.asList(SideEffect.FATIGUE, SideEffect.PAIN));
        List<Checkin> history = Checkin.listFromJson(new JSONArray(
                new JSONArray().put(first.toJson()).put(second.toJson()).toString()));
        assertEquals(2, history.size());
        assertEquals(first.date, history.get(0).date);
        assertEquals(first.effects, history.get(0).effects);
        assertEquals(second.date, history.get(1).date);
        assertEquals(second.effects, history.get(1).effects);
    }

    @Test
    public void everyEffectHasItsOwnCode() {
        Set<String> codes = new HashSet<>();
        for (SideEffect effect : SideEffect.values()) {
            codes.add(effect.getApiCode());
        }
        assertEquals(SideEffect.values().length, codes.size());
    }
}
