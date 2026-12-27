package tn.chifaa.api.service;

import java.util.List;

import tn.chifaa.api.service.dto.SafetyEventDTO;
import tn.chifaa.api.service.dto.SafetyEventUpdateDTO;

/** B3 : file de sécurité. staffId est la personne connectée, pour le journal d'accès. */
public interface SafetyService {

    /** Du plus grave au moins grave, puis du plus ancien au plus récent. */
    List<SafetyEventDTO> findEvents(String staffId);

    SafetyEventDTO findEvent(String staffId, String eventId);

    /** Codes des référents à qui un événement peut être attribué. */
    List<String> findReviewers();

    /** Un événement en cours a un référent ; un événement résolu ou clos a aussi une action. */
    SafetyEventDTO update(String staffId, String eventId, SafetyEventUpdateDTO update);
}
