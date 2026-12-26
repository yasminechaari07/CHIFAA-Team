package tn.chifaa.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.chifaa.api.entity.Organisation;

public interface OrganisationRepository extends JpaRepository<Organisation, String> {
}
