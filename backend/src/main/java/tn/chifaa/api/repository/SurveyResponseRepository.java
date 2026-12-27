package tn.chifaa.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.chifaa.api.entity.SurveyResponse;

public interface SurveyResponseRepository extends JpaRepository<SurveyResponse, String> {

    List<SurveyResponse> findByUserUserPidOrderBySurveyDateAsc(String userPid);
}
