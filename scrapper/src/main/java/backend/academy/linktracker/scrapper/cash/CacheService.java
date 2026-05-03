package backend.academy.linktracker.scrapper.cash;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;
import java.time.Duration;

@Service
public class CacheService {

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;
    private final long ttl;

    public CacheService(
        RedisTemplate<String, String> redisTemplate,
        @Value("${app.cache.ttl-seconds}") long ttl
    ) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = new ObjectMapper();
        this.ttl = ttl;
    }

    private String buildKey(Long chatId) {
        return "links:" + chatId;
    }

    public void put(Long chatId, Object value) {
        try {
            String json = objectMapper.writeValueAsString(value);
            redisTemplate.opsForValue().set(buildKey(chatId), json, Duration.ofSeconds(ttl));
        } catch (Exception e) {
            throw new RuntimeException("Cache put error", e);
        }
    }

    public <T> T get(Long chatId, Class<T> clazz) {
        try {
            String json = redisTemplate.opsForValue().get(buildKey(chatId));
            if (json == null) return null;
            return objectMapper.readValue(json, clazz);
        } catch (Exception e) {
            throw new RuntimeException("Cache get error", e);
        }
    }

    public void evict(Long chatId) {
        redisTemplate.delete(buildKey(chatId));
    }
}
