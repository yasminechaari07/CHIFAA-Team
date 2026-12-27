package tn.chifaa.api.service;

import java.util.List;

import tn.chifaa.api.service.dto.DataRequestClosingDTO;
import tn.chifaa.api.service.dto.DataRequestDTO;
import tn.chifaa.api.service.dto.MyDataRequestDTO;

/** B5 : demandes des utilisatrices sur leurs données. */
public interface DataRequestService {

    /** Demandes de cette utilisatrice seulement, de la plus récente à la plus ancienne. */
    List<MyDataRequestDTO> findMine(String userPid);

    /** 409 si une demande du même type est déjà ouverte. */
    MyDataRequestDTO create(String userPid, String type);

    /** Toutes les demandes, les ouvertes d'abord. */
    List<DataRequestDTO> findAll(String staffId);

    DataRequestDTO find(String staffId, String requestId);

    /** Le membre connecté s'occupe de la demande ; 409 si elle est déjà traitée. */
    DataRequestDTO take(String staffId, String requestId);

    /** Clôt la demande avec une réponse ; 409 si elle est déjà traitée. */
    DataRequestDTO close(String staffId, String requestId, DataRequestClosingDTO closing);

    /**
     * Supprime définitivement le compte de l'utilisatrice, et clôt ses demandes ouvertes.
     * 400 si la confirmation n'est pas le numéro de la demande ; 409 si ce n'est pas une demande de
     * suppression ouverte, prise en charge par ce membre.
     */
    DataRequestDTO deleteAccount(String staffId, String requestId, String confirmation);
}
