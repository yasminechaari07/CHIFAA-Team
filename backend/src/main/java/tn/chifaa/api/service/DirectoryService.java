package tn.chifaa.api.service;

import java.util.List;

import tn.chifaa.api.service.dto.ServiceDTO;

/** Annuaire de services (M6), en lecture seule. */
public interface DirectoryService {

    /** Filtres facultatifs, null = tous. */
    List<ServiceDTO> findServices(String governorate, String serviceType);

    /** 404 si le service n'existe pas. */
    ServiceDTO findService(String orgId);
}
