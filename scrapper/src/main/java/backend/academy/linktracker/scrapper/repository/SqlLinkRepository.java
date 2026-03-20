package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.dto.LinkResponse;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@ConditionalOnProperty(name = "access-type", havingValue = "SQL")
public class SqlLinkRepository implements LinkRepository {

    private final JdbcTemplate jdbc;

    public SqlLinkRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional
    public void add(Long chatId, String url, List<String> tags) {
        log.debug("SQL: adding link url={} to chatId={}", url, chatId);
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbc.update(
                connection -> {
                    try (PreparedStatement ps = connection.prepareStatement(
                            "INSERT INTO links(url) VALUES (?) ON CONFLICT (url) DO UPDATE SET url = EXCLUDED.url RETURNING id",
                            Statement.RETURN_GENERATED_KEYS)) {
                        ps.setString(1, url);
                        return ps;
                    }
                },
                keyHolder);

        Long linkId = keyHolder.getKey().longValue();

        jdbc.update("""
        INSERT INTO chat_link(chat_id, link_id)
        VALUES (?, ?)
        ON CONFLICT DO NOTHING
    """, chatId, linkId);

        if (tags != null && !tags.isEmpty()) {
            saveTags(linkId, tags);
        }
    }

    @Override
    public List<LinkResponse> getLinks(Long chatId) {
        return jdbc.query(
                """
            SELECT l.id, l.url,
                   COALESCE(
                       (SELECT array_agg(t.name)
                        FROM link_tags lt
                        JOIN tags t ON lt.tag_id = t.id
                        WHERE lt.link_id = l.id),
                       ARRAY[]::text[]
                   ) as tags
            FROM links l
            JOIN chat_link cl ON l.id = cl.link_id
            WHERE cl.chat_id = ?
        """,
                (rs, rowNum) -> {
                    String[] tagsArray = (String[]) rs.getArray("tags").getArray();
                    return new LinkResponse(
                            rs.getLong("id"),
                            rs.getString("url"),
                            tagsArray != null ? List.of(tagsArray) : List.of(),
                            List.of());
                },
                chatId);
    }

    @Override
    public void remove(Long chatId, String url) {
        log.debug("SQL: removing link url={} from chatId={}", url, chatId);
        jdbc.update("""
            DELETE FROM chat_link
            WHERE chat_id = ?
              AND link_id = (SELECT id FROM links WHERE url = ?)
        """, chatId, url);
    }

    @Override
    public List<LinkResponse> getAllLinks() {
        return jdbc.query("""
            SELECT l.id, l.url,
                   COALESCE(
                       (SELECT array_agg(t.name)
                        FROM link_tags lt
                        JOIN tags t ON lt.tag_id = t.id
                        WHERE lt.link_id = l.id),
                       ARRAY[]::text[]
                   ) as tags
            FROM links l
        """, (rs, rowNum) -> {
            String[] tagsArray = (String[]) rs.getArray("tags").getArray();
            return new LinkResponse(
                    rs.getLong("id"),
                    rs.getString("url"),
                    tagsArray != null ? List.of(tagsArray) : List.of(),
                    List.of());
        });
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

    private void saveTags(Long linkId, List<String> tags) {
        for (String tagName : tags) {

            KeyHolder tagKeyHolder = new GeneratedKeyHolder();

            jdbc.update(
                    connection -> {
                        try (PreparedStatement ps = connection.prepareStatement(
                                "INSERT INTO tags(name) VALUES (?) ON CONFLICT (name) DO UPDATE SET name = EXCLUDED.name RETURNING id",
                                Statement.RETURN_GENERATED_KEYS)) {
                            ps.setString(1, tagName);
                            return ps;
                        }
                    },
                    tagKeyHolder);

            Long tagId = tagKeyHolder.getKey().longValue();

            jdbc.update("""
            INSERT INTO link_tags(link_id, tag_id)
            VALUES (?, ?)
            ON CONFLICT DO NOTHING
        """, linkId, tagId);
        }
    }

    private static final Logger log = LoggerFactory.getLogger(SqlLinkRepository.class);
}
