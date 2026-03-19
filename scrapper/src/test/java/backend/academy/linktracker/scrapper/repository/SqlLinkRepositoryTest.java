package backend.academy.linktracker.scrapper.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.scrapper.dto.LinkResponse;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
class SqlLinkRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    private SqlLinkRepository linkRepository;
    private SqlChatRepository chatRepository;
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setUrl(postgres.getJdbcUrl());
        dataSource.setUsername(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());

        jdbcTemplate = new JdbcTemplate(dataSource);

        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS chats (
                    id BIGINT PRIMARY KEY
                )
            """);

        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS links (
                    id BIGSERIAL PRIMARY KEY,
                    url TEXT UNIQUE NOT NULL
                )
            """);

        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS chat_link (
                    chat_id BIGINT REFERENCES chats(id),
                    link_id BIGINT REFERENCES links(id),
                    PRIMARY KEY (chat_id, link_id)
                )
            """);

        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS tags (
                    id BIGSERIAL PRIMARY KEY,
                    name VARCHAR(255) UNIQUE NOT NULL
                )
            """);

        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS link_tags (
                    link_id BIGINT REFERENCES links(id) ON DELETE CASCADE,
                    tag_id BIGINT REFERENCES tags(id) ON DELETE CASCADE,
                    PRIMARY KEY (link_id, tag_id)
                )
            """);

        jdbcTemplate.execute("DELETE FROM link_tags");
        jdbcTemplate.execute("DELETE FROM tags");
        jdbcTemplate.execute("DELETE FROM chat_link");
        jdbcTemplate.execute("DELETE FROM links");
        jdbcTemplate.execute("DELETE FROM chats");

        linkRepository = new SqlLinkRepository(jdbcTemplate);
        chatRepository = new SqlChatRepository(jdbcTemplate);
    }

    @Test
    void shouldAddLinkWithoutTags() {

        chatRepository.add(1L);

        linkRepository.add(1L, "https://github.com/a/b", List.of());

        List<LinkResponse> links = linkRepository.getLinks(1L);
        assertEquals(1, links.size());
        assertEquals("https://github.com/a/b", links.get(0).url());
        assertTrue(links.get(0).tags().isEmpty());
    }

    @Test
    void shouldAddLinkWithTags() {
        chatRepository.add(1L);
        List<String> tags = List.of("java", "spring", "test");

        linkRepository.add(1L, "https://github.com/a/b", tags);

        List<LinkResponse> links = linkRepository.getLinks(1L);
        assertEquals(1, links.size());
        assertEquals("https://github.com/a/b", links.get(0).url());
        assertEquals(3, links.get(0).tags().size());
        assertTrue(links.get(0).tags().containsAll(tags));
    }

    @Test
    void shouldRemoveLink() {
        chatRepository.add(1L);
        linkRepository.add(1L, "https://github.com/a/b", List.of("java"));

        linkRepository.remove(1L, "https://github.com/a/b");

        List<LinkResponse> links = linkRepository.getLinks(1L);
        assertTrue(links.isEmpty());

        List<String> allTags = jdbcTemplate.queryForList("SELECT name FROM tags", String.class);
        assertEquals(1, allTags.size());
        assertEquals("java", allTags.get(0));
    }

    @Test
    void shouldFindChatsByUrl() {
        chatRepository.add(1L);
        chatRepository.add(2L);
        linkRepository.add(1L, "https://github.com/a/b", List.of());
        linkRepository.add(2L, "https://github.com/a/b", List.of());

        List<Long> chats = linkRepository.findChatsByUrl("https://github.com/a/b");

        assertEquals(2, chats.size());
        assertTrue(chats.containsAll(List.of(1L, 2L)));
    }

    @Test
    void shouldGetAllLinks() {
        chatRepository.add(1L);
        chatRepository.add(2L);
        linkRepository.add(1L, "https://github.com/a/b", List.of("java"));
        linkRepository.add(2L, "https://github.com/c/d", List.of("kotlin"));

        List<LinkResponse> allLinks = linkRepository.getAllLinks();

        assertEquals(2, allLinks.size());
    }

    @Test
    void shouldNotAddDuplicateLinkForSameChat() {
        chatRepository.add(1L);
        linkRepository.add(1L, "https://github.com/a/b", List.of());

        linkRepository.add(1L, "https://github.com/a/b", List.of("java"));

        List<LinkResponse> links = linkRepository.getLinks(1L);
        assertEquals(1, links.size());
        assertEquals(1, links.getFirst().tags().size());
        assertEquals("java", links.getFirst().tags().getFirst());
    }

}
