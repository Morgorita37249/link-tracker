package backend.academy.linktracker.scrapper.repository;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
class SqlChatRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
        .withDatabaseName("testdb")
        .withUsername("test")
        .withPassword("test");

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
        jdbcTemplate.execute("DELETE FROM chats");

        chatRepository = new SqlChatRepository(jdbcTemplate);
    }

    @Test
    void shouldAddChat() {
        chatRepository.add(1L);
        assertTrue(chatRepository.exists(1L));
    }

    @Test
    void shouldRemoveChat() {
        chatRepository.add(1L);
        chatRepository.remove(1L);
        assertFalse(chatRepository.exists(1L));
    }

    @Test
    void shouldNotAddDuplicateChat() {
        chatRepository.add(1L);
        chatRepository.add(1L);

        assertTrue(chatRepository.exists(1L));

        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM chats WHERE id = 1",
            Integer.class
        );
        assertTrue(count == 1);
    }
}
