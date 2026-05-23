package backend.academy.linktracker.scrapper.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Testcontainers
@SpringBootTest(classes = {LinkServiceCompleteCacheTest.TestConfig.class})
class LinkServiceCompleteCacheTest {

    @Container
    static GenericContainer<?> valkey = new GenericContainer<>("valkey/valkey:7.2").withExposedPorts(6379);

    @Configuration
    @EnableCaching
    static class TestConfig {

        @Bean
        public RedisConnectionFactory redisConnectionFactory() {
            LettuceConnectionFactory factory =
                    new LettuceConnectionFactory(valkey.getHost(), valkey.getMappedPort(6379));
            factory.afterPropertiesSet();
            return factory;
        }

        @Bean
        public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
            RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                    .entryTtl(Duration.ofSeconds(2))
                    .serializeKeysWith(
                            RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                    .serializeValuesWith(
                            RedisSerializationContext.SerializationPair.fromSerializer(RedisSerializer.json()));

            return RedisCacheManager.builder(connectionFactory)
                    .cacheDefaults(config)
                    .build();
        }

        @Bean
        public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
            RedisTemplate<String, Object> template = new RedisTemplate<>();
            template.setConnectionFactory(connectionFactory);
            template.setKeySerializer(new StringRedisSerializer());
            template.setValueSerializer(RedisSerializer.json());
            template.afterPropertiesSet();
            return template;
        }

        @Bean
        public LinkService linkService(LinkRepository linkRepository, ChatRepository chatRepository) {
            return new LinkService(chatRepository, linkRepository);
        }
    }

    @MockitoBean
    private LinkRepository linkRepository;

    @MockitoBean
    private ChatRepository chatRepository;

    @Autowired
    private LinkService linkService;

    @Autowired
    private CacheManager cacheManager;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @BeforeEach
    void setUp() {
        redisTemplate.keys("links::*").forEach(redisTemplate::delete);
    }

    @Test
    void testCacheStoresData() {
        Long chatId = 1L;
        List<LinkResponse> links = List.of(new LinkResponse(1L, "https://github.com/test", List.of(), List.of()));

        when(linkRepository.getLinks(chatId)).thenReturn(links);

        linkService.listLinks(chatId);
        linkService.listLinks(chatId);

        verify(linkRepository, times(1)).getLinks(chatId);

        String cacheKey = "links::" + chatId;
        assertThat(redisTemplate.hasKey(cacheKey)).isTrue();
    }

    @Test
    void testCacheEvictOnAddLink() {
        Long chatId = 2L;
        when(linkRepository.getLinks(chatId)).thenReturn(List.of());
        when(chatRepository.exists(chatId)).thenReturn(true);

        linkService.listLinks(chatId);

        String cacheKey = "links::" + chatId;
        assertThat(redisTemplate.hasKey(cacheKey))
                .as("Cache should exist after listLinks")
                .isTrue();

        AddLinkRequest request = new AddLinkRequest("https://github.com/test", List.of(), List.of());

        when(linkRepository.getLinks(chatId)).thenReturn(List.of());

        linkService.addLink(chatId, request);

        await().atMost(Duration.ofSeconds(2))
                .pollInterval(Duration.ofMillis(100))
                .until(() -> !redisTemplate.hasKey(cacheKey));

        assertThat(redisTemplate.hasKey(cacheKey)).isFalse();
    }

    @Test
    void testCacheEvictOnRemoveLink() {
        Long chatId = 3L;

        List<LinkResponse> existingLinks =
                List.of(new LinkResponse(1L, "https://github.com/test", List.of(), List.of()));
        when(linkRepository.getLinks(chatId)).thenReturn(existingLinks);
        when(chatRepository.exists(chatId)).thenReturn(true);

        linkService.listLinks(chatId);

        String cacheKey = "links::" + chatId;
        assertThat(redisTemplate.hasKey(cacheKey)).isTrue();

        RemoveLinkRequest request = new RemoveLinkRequest("https://github.com/test");
        linkService.removeLink(chatId, request);

        assertThat(redisTemplate.hasKey(cacheKey)).isFalse();
    }

    @Test
    void testCacheExpiresAfterTTL() throws InterruptedException {
        Long chatId = 4L;
        when(linkRepository.getLinks(chatId))
                .thenReturn(List.of(new LinkResponse(1L, "https://github.com/test", List.of(), List.of())));
        linkService.listLinks(chatId);

        String cacheKey = "links::" + chatId;
        Thread.sleep(3000);
        assertThat(redisTemplate.hasKey(cacheKey)).isFalse();
    }

    @Test
    void testDifferentChatsHaveDifferentCaches() {
        Long chatId1 = 10L;
        Long chatId2 = 20L;

        List<LinkResponse> links1 = List.of(new LinkResponse(1L, "https://github.com/user1", List.of(), List.of()));
        List<LinkResponse> links2 = List.of(new LinkResponse(2L, "https://github.com/user2", List.of(), List.of()));

        when(linkRepository.getLinks(chatId1)).thenReturn(links1);
        when(linkRepository.getLinks(chatId2)).thenReturn(links2);

        linkService.listLinks(chatId1);
        linkService.listLinks(chatId2);

        assertThat(redisTemplate.hasKey("links::" + chatId1)).isTrue();
        assertThat(redisTemplate.hasKey("links::" + chatId2)).isTrue();

        verify(linkRepository, times(1)).getLinks(chatId1);
        verify(linkRepository, times(1)).getLinks(chatId2);
    }
}
