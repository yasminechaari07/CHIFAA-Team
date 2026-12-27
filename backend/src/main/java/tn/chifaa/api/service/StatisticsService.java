package tn.chifaa.api.service;

import tn.chifaa.api.service.dto.StatisticsDTO;

/** B7 : statistiques agrégées. Ni donnée de santé, ni contenu de conversation. */
public interface StatisticsService {

    StatisticsDTO findStatistics(String staffId);
}
