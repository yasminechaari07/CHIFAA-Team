package tn.chifaa.api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import tn.chifaa.api.entity.ChatSession;

public interface ChatSessionRepository extends JpaRepository<ChatSession, String> {

    /** Vide si la conversation n'existe pas ou appartient à une autre utilisatrice. */
    Optional<ChatSession> findBySessionIdAndUserUserPid(String sessionId, String userPid);

    /** De la plus récente à la plus ancienne (rowid de SQLite : ordre de création). */
    @Query(value = "select * from chat_sessions where user_pid = ?1 order by started_at desc, rowid desc",
            nativeQuery = true)
    List<ChatSession> findHistory(String userPid);
}
