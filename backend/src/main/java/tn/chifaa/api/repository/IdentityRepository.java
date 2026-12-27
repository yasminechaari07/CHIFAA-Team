package tn.chifaa.api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.chifaa.api.entity.Identity;

public interface IdentityRepository extends JpaRepository<Identity, String> {

    boolean existsByPhoneHash(String phoneHash);

    Optional<Identity> findByUserUserPid(String userPid);

    Optional<Identity> findByPhoneHash(String phoneHash);
}
