package tn.chifaa.api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import tn.chifaa.api.entity.Message;

public interface MessageRepository extends JpaRepository<Message, String> {

    /** Du plus ancien au plus récent ; dans la même seconde, ordre d'écriture (rowid de SQLite). */
    @Query(value = "select * from messages where session_id = ?1 order by message_timestamp, rowid",
            nativeQuery = true)
    List<Message> findConversation(String sessionId);

    /** Vide si rien n'a encore été écrit. */
    @Query(value = "select * from messages where session_id = ?1 order by message_timestamp, rowid limit 1",
            nativeQuery = true)
    Optional<Message> findFirstMessage(String sessionId);

    /** Réponse du compagnon ; vide si elle n'est pas dans cette conversation. */
    Optional<Message> findByMessageIdAndSessionSessionIdAndSenderRole(String messageId, String sessionId,
                                                                      String senderRole);
}
