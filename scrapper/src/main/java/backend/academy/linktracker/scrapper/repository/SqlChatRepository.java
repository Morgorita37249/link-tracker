package backend.academy.linktracker.scrapper.repository;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "access-type", havingValue = "SQL")
public class SqlChatRepository implements ChatRepository{
    private final JdbcTemplate jdbc;

    public SqlChatRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void add(Long chatId) {
        jdbc.update("INSERT INTO chats(id) VALUES (?) ON CONFLICT DO NOTHING", chatId);
    }

    @Override
    public void remove(Long chatId) {
        jdbc.update("DELETE FROM chats WHERE id = ?", chatId);
    }

    @Override
    public boolean exists(Long chatId) {
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM chats WHERE id = ?",
            Integer.class,
            chatId
        );
        return count != null && count > 0;
    }}
