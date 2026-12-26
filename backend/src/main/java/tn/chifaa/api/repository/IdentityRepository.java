package tn.chifaa.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.chifaa.api.entity.Identity;

public interface IdentityRepository extends JpaRepository<Identity, String> {

    boolean existsByPhoneHash(String phoneHash);
}
