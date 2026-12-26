package tn.chifaa.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.chifaa.api.entity.User;

public interface UserRepository extends JpaRepository<User, String> {
}
