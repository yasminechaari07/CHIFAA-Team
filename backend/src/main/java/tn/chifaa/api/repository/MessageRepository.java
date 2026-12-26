package tn.chifaa.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.chifaa.api.entity.Message;

public interface MessageRepository extends JpaRepository<Message, String> {
}
