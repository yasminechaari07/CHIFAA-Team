package com.example.projet_chifaa.health;

import androidx.annotation.Nullable;

import com.example.projet_chifaa.ui.ApiChoice;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.EnumSet;
import java.util.Set;

/** Parcours de soins déclaré. Aucune réponse n'est obligatoire : null = sans réponse. */
public class CareJourney {

    public static final int NO_YEAR = 0;
    public static final int YEAR_NOT_SAID = -1;

    @Nullable
    CancerType cancerType;
    @Nullable
    CarePhase phase;
    @Nullable
    DiagnosisPeriod diagnosisPeriod;
    /** Année, {@link #NO_YEAR} sans réponse ou {@link #YEAR_NOT_SAID}. */
    int diagnosisYear = NO_YEAR;
    final Set<Treatment> treatments = EnumSet.noneOf(Treatment.class);
    @Nullable
    FacilityType facility;

    /** Réponses envoyées au serveur. Une réponse sans valeur dans la base est envoyée vide. */
    JSONObject toJson() throws JSONException {
        JSONArray treatmentCodes = new JSONArray();
        for (Treatment treatment : treatments) {
            treatmentCodes.put(treatment.getApiCode());
        }
        return new JSONObject()
                .put("cancerType", codeOf(cancerType))
                .put("carePhase", codeOf(phase))
                .put("diagnosisPeriodBand", codeOf(diagnosisPeriod))
                .put("diagnosisYear", diagnosisYear > 0 ? diagnosisYear : JSONObject.NULL)
                .put("treatments", treatmentCodes)
                .put("facilityType", codeOf(facility));
    }

    static CareJourney fromJson(JSONObject json) throws JSONException {
        CareJourney journey = new CareJourney();
        journey.cancerType = ApiChoice.find(CancerType.values(), text(json, "cancerType"));
        journey.phase = ApiChoice.find(CarePhase.values(), text(json, "carePhase"));
        journey.diagnosisPeriod = ApiChoice.find(DiagnosisPeriod.values(),
                text(json, "diagnosisPeriodBand"));
        journey.diagnosisYear = json.isNull("diagnosisYear") ? NO_YEAR : json.getInt("diagnosisYear");
        JSONArray treatmentCodes = json.getJSONArray("treatments");
        for (int i = 0; i < treatmentCodes.length(); i++) {
            Treatment treatment = ApiChoice.find(Treatment.values(), treatmentCodes.getString(i));
            if (treatment != null) {
                journey.treatments.add(treatment);
            }
        }
        journey.facility = ApiChoice.find(FacilityType.values(), text(json, "facilityType"));
        return journey;
    }

    private static Object codeOf(@Nullable ApiChoice choice) {
        return choice == null || choice.getApiCode() == null ? JSONObject.NULL : choice.getApiCode();
    }

    @Nullable
    private static String text(JSONObject json, String key) throws JSONException {
        return json.isNull(key) ? null : json.getString(key);
    }

    CareJourney copy() {
        CareJourney copy = new CareJourney();
        copy.cancerType = cancerType;
        copy.phase = phase;
        copy.diagnosisPeriod = diagnosisPeriod;
        copy.diagnosisYear = diagnosisYear;
        copy.treatments.addAll(treatments);
        copy.facility = facility;
        return copy;
    }

    boolean sameAs(CareJourney other) {
        return cancerType == other.cancerType
                && phase == other.phase
                && diagnosisPeriod == other.diagnosisPeriod
                && diagnosisYear == other.diagnosisYear
                && treatments.equals(other.treatments)
                && facility == other.facility;
    }
}
