package tn.chifaa.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.chifaa.api.entity.Staff;

public interface StaffRepository extends JpaRepository<Staff, String> {
}
