package tn.chifaa.api.service;

import java.util.List;

import tn.chifaa.api.service.dto.ServiceEditDTO;
import tn.chifaa.api.service.dto.StaffServiceDTO;

/** B4 : gestion de l'annuaire. */
public interface StaffDirectoryService {

    /** Les services à revérifier (plus de 12 mois) en premier. */
    List<StaffServiceDTO> findServices();

    StaffServiceDTO findService(String orgId);

    /** Ajoute un service vérifié aujourd'hui : le moyen de vérification est obligatoire. */
    StaffServiceDTO create(ServiceEditDTO service);

    /** Ne change pas la date de vérification. */
    StaffServiceDTO update(String orgId, ServiceEditDTO service);

    /** Note que le service a été vérifié aujourd'hui. */
    StaffServiceDTO verify(String orgId, String verificationMethod);
}
