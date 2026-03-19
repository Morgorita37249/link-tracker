package backend.academy.linktracker.scrapper.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.scrapper.entity.ChatEntity;
import backend.academy.linktracker.scrapper.repository.jpa.JpaChatRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Testcontainers
@ContextConfiguration(initializers = OrmLinkRepositoryTest.Initializer.class)
@TestPropertySource(properties = {"spring.jpa.hibernate.ddl-auto=create-drop", "access-type=ORM"})
class OrmLinkRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("test")
            .withUsername("test")
            .withPassword("test");

    @Autowired
    private OrmLinkRepository linkRepository;

    @Autowired
    private JpaChatRepository chatRepository;

    @BeforeEach
    void setup() {
        chatRepository.deleteAll();
        chatRepository.save(new ChatEntity(1L));
    }

    @Test
    void shouldAddLink() {
        linkRepository.add(1L, "https://test.com", List.of("java"));

        var links = linkRepository.getLinks(1L);

        assertEquals(1, links.size());
        assertEquals("https://test.com", links.getFirst().url());
        assertEquals(List.of("java"), links.getFirst().tags());
    }

    @Test
    void shouldNotDuplicateLink() {
        linkRepository.add(1L, "https://test.com", List.of());
        linkRepository.add(1L, "https://test.com", List.of());

        var links = linkRepository.getLinks(1L);

        assertEquals(1, links.size());
    }

    @Test
    void shouldRemoveLink() {
        linkRepository.add(1L, "https://test.com", List.of());

        linkRepository.remove(1L, "https://test.com");

        var links = linkRepository.getLinks(1L);

        assertTrue(links.isEmpty());
    }

    @Test
    void shouldFindChatsByUrl() {
        linkRepository.add(1L, "https://test.com", List.of());

        var chats = linkRepository.findChatsByUrl("https://test.com");

        assertEquals(List.of(1L), chats);
    }

    static class Initializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {
        @Override
        public void initialize(ConfigurableApplicationContext context) {
            TestPropertyValues.of(
                            "spring.datasource.url=" + postgres.getJdbcUrl(),
                            "spring.datasource.username=" + postgres.getUsername(),
                            "spring.datasource.password=" + postgres.getPassword())
                    .applyTo(context);
        }
    }
}
