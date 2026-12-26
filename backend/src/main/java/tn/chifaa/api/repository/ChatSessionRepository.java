package tn.chifaa.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.chifaa.api.entity.ChatSession;

public interface ChatSessionRepository extends JpaRepository<ChatSession, String> {
}
