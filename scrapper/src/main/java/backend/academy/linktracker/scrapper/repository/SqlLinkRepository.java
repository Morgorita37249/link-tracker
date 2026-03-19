package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.dto.LinkResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
@ConditionalOnProperty(name = "access-type", havingValue = "SQL")
public class SqlLinkRepository implements LinkRepository{

    private final JdbcTemplate jdbc;

    public SqlLinkRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void add(Long chatId, String url, List<String> tags) {

        Long linkId = jdbc.queryForObject("""
            INSERT INTO links(url)
            VALUES (?)
            ON CONFLICT (url) DO UPDATE SET url = EXCLUDED.url
            RETURNING id
        """, Long.class, url);

        jdbc.update("""
            INSERT INTO chat_link(chat_id, link_id)
            VALUES (?, ?)
            ON CONFLICT DO NOTHING
        """, chatId, linkId);
    }

    @Override
    public List<LinkResponse> getLinks(Long chatId) {
        return jdbc.query("""
            SELECT l.id, l.url
            FROM links l
            JOIN chat_link cl ON l.id = cl.link_id
            WHERE cl.chat_id = ?
        """, (rs, rowNum) ->
            new LinkResponse(
                rs.getLong("id"),
                rs.getString("url"),
                List.of(),
                List.of()
            ), chatId);
    }
    @Override
    public void remove(Long chatId, String url) {
        jdbc.update("""
            DELETE FROM chat_link
            WHERE chat_id = ?
              AND link_id = (SELECT id FROM links WHERE url = ?)
        """, chatId, url);
    }
    @Override
    public List<LinkResponse> getAllLinks() {
        return jdbc.query("""
            SELECT id, url FROM links
        """, (rs, rowNum) ->
            new LinkResponse(
                rs.getLong("id"),
                rs.getString("url"),
                List.of(),
                List.of()
            ));
    }
    @Override
    public List<Long> findChatsByUrl(String url) {
        return jdbc.query("""
            SELECT cl.chat_id
            FROM chat_link cl
            JOIN links l ON cl.link_id = l.id
            WHERE l.url = ?
        """, (rs, rowNum) -> rs.getLong("chat_id"), url);
    }
}
