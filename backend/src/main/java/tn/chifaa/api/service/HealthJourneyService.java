package tn.chifaa.api.service;

import tn.chifaa.api.service.dto.FertilityDTO;
import tn.chifaa.api.service.dto.HealthJourneyDTO;

/** « Mon parcours » et choix fertilité (table health_profiles). Tout exige le consentement santé (403 sinon). */
public interface HealthJourneyService {

    /** Parcours enregistré, ou réponses vides s'il n'a jamais été rempli. */
    HealthJourneyDTO find(String userPid);

    HealthJourneyDTO save(String userPid, HealthJourneyDTO journey);

    FertilityDTO findFertility(String userPid);

    /** Ne touche pas aux réponses de « Mon parcours ». */
    FertilityDTO saveFertility(String userPid, FertilityDTO choice);
}
