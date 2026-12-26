package tn.chifaa.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.chifaa.api.entity.DataRequest;

public interface DataRequestRepository extends JpaRepository<DataRequest, String> {
}
