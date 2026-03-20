package backend.academy.linktracker.scrapper.repository.jpa;

import backend.academy.linktracker.scrapper.entity.LinkEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaLinkRepository extends JpaRepository<LinkEntity, Long> {

    Optional<LinkEntity> findByUrl(String url);

    @Query("""
            SELECT DISTINCT l
            FROM LinkEntity l
            JOIN l.chats c
            LEFT JOIN FETCH l.tags
            WHERE c.id = :chatId
        """)
    List<LinkEntity> findAllByChatId(@Param("chatId") Long chatId);

    @Query("SELECT c.id FROM LinkEntity l JOIN l.chats c WHERE l.url = :url")
    List<Long> findChatIdsByUrl(@Param("url") String url);
}
