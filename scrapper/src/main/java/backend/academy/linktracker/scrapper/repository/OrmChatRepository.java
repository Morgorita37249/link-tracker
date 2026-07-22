package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.entity.ChatEntity;
import backend.academy.linktracker.scrapper.repository.jpa.JpaChatRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@ConditionalOnProperty(name = "access-type", havingValue = "ORM")
public class OrmChatRepository implements ChatRepository {

    private final JpaChatRepository jpaChatRepository;

    public OrmChatRepository(JpaChatRepository jpaChatRepository) {
        this.jpaChatRepository = jpaChatRepository;
    }

    @Override
    @Transactional
    public void add(Long chatId) {
        if (!exists(chatId)) {
            jpaChatRepository.save(new ChatEntity(chatId));
            log.debug("Adding chat: {}", chatId);
        }
    }

    @Override
    @Transactional
    public void remove(Long chatId) {
        jpaChatRepository.deleteById(chatId);
        log.debug("Removing chat: {}", chatId);
    }

    @Override
    public boolean exists(Long chatId) {
        return jpaChatRepository.existsById(chatId);
    }

    private static final Logger log = LoggerFactory.getLogger(OrmChatRepository.class);
}
