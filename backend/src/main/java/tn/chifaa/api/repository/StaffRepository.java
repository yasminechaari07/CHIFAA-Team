package tn.chifaa.api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.chifaa.api.entity.Staff;

public interface StaffRepository extends JpaRepository<Staff, String> {

    Optional<Staff> findByLogin(String login);

    List<Staff> findByRoleAndActiveTrueOrderByStaffId(String role);
}
