package com.example.projet_chifaa.health;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/** Choix fertilité : valeur enregistrée, puis relue. */
public class FertilityInterestTest {

    @Test
    public void yesAndNoAreReadAgainAndPreferNotToSayIsEmpty() {
        assertEquals(FertilityInterest.YES, FertilityInterest.of(FertilityInterest.YES.apiValue));
        assertEquals(FertilityInterest.NO, FertilityInterest.of(FertilityInterest.NO.apiValue));
        assertNull(FertilityInterest.of(FertilityInterest.PREFER_NOT_TO_SAY.apiValue));
    }
}
