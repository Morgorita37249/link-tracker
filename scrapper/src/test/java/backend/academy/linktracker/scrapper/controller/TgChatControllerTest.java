package backend.academy.linktracker.scrapper.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.scrapper.exception.ChatAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.repository.SqlChatRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@ContextConfiguration(initializers = {TgChatControllerTest.Initializer.class})
class TgChatControllerTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
        .withDatabaseName("testdb")
        .withUsername("test")
        .withPassword("test");

    private SqlChatRepository chatRepository;
    private TgChatController controller;
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate = new JdbcTemplate(
            new org.springframework.jdbc.datasource.DriverManagerDataSource(
                postgres.getJdbcUrl(),
                postgres.getUsername(),
                postgres.getPassword()
            )
        );
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS chats (id BIGINT PRIMARY KEY)");

        jdbcTemplate.execute("DELETE FROM chats");

        chatRepository = new SqlChatRepository(jdbcTemplate);
        controller = new TgChatController(chatRepository);
    }

    @Test
    void shouldRegisterChat() {
        ResponseEntity<Void> response = controller.register(1L);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(chatRepository.exists(1L));
    }

    @Test
    void shouldThrowExceptionWhenRegisteringDuplicateChat() {
        controller.register(1L);
        assertThrows(ChatAlreadyExistsException.class, () -> {
            controller.register(1L);
        });
    }

    @Test
    void shouldDeleteChat() {
        controller.register(1L);

        ResponseEntity<Void> response = controller.delete(1L);

        assertEquals(200, response.getStatusCode().value());
        assertTrue(!chatRepository.exists(1L));
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentChat() {
        assertThrows(ChatNotFoundException.class, () -> {
            controller.delete(999L);
        });
    }

    static class Initializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {
        @Override
        public void initialize(ConfigurableApplicationContext context) {
            TestPropertyValues.of(
                "spring.datasource.url=" + postgres.getJdbcUrl(),
                "spring.datasource.username=" + postgres.getUsername(),
                "spring.datasource.password=" + postgres.getPassword()
            ).applyTo(context);
        }
    }
}
