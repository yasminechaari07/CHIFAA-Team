package com.example.projet_chifaa.health;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.projet_chifaa.ui.ApiChoice;

import org.json.JSONObject;
import org.junit.Test;

/** Conversion de « Mon parcours » vers le serveur, et retour. Réponses fictives. */
public class CareJourneyTest {

    private static CareJourney sendAndReadAgain(CareJourney journey) throws Exception {
        return CareJourney.fromJson(new JSONObject(journey.toJson().toString()));
    }

    @Test
    public void answersAreTheSameAfterSavingAndReading() throws Exception {
        CareJourney journey = new CareJourney();
        journey.cancerType = CancerType.BREAST;
        journey.phase = CarePhase.IN_TREATMENT;
        journey.diagnosisPeriod = DiagnosisPeriod.FROM_1_TO_2_YEARS;
        journey.diagnosisYear = 2024;
        journey.treatments.add(Treatment.SURGERY);
        journey.treatments.add(Treatment.HORMONE_THERAPY);
        journey.facility = FacilityType.PREFER_NOT_TO_SAY;

        assertEquals("1\u20132 yrs", journey.toJson().getString("diagnosisPeriodBand"));
        assertTrue(sendAndReadAgain(journey).sameAs(journey));
    }

    @Test
    public void emptyJourneyStaysEmpty() throws Exception {
        assertTrue(sendAndReadAgain(new CareJourney()).sameAs(new CareJourney()));
    }

    @Test
    public void preferNotToSayIsSavedEmptyWhenTheDatabaseHasNoValue() throws Exception {
        CareJourney journey = new CareJourney();
        journey.phase = CarePhase.PREFER_NOT_TO_SAY;
        journey.diagnosisPeriod = DiagnosisPeriod.PREFER_NOT_TO_SAY;
        journey.diagnosisYear = CareJourney.YEAR_NOT_SAID;

        assertTrue(journey.toJson().isNull("carePhase"));
        assertTrue(journey.toJson().isNull("diagnosisPeriodBand"));
        assertTrue(journey.toJson().isNull("diagnosisYear"));
        assertTrue(sendAndReadAgain(journey).sameAs(new CareJourney()));
    }

    @Test
    public void unknownCodeIsReadAsNoAnswer() {
        assertNull(ApiChoice.find(CarePhase.values(), "ancien-code"));
    }
}
