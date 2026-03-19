package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.entity.ChatEntity;
import backend.academy.linktracker.scrapper.entity.LinkEntity;
import backend.academy.linktracker.scrapper.entity.TagEntity;
import backend.academy.linktracker.scrapper.repository.jpa.JpaChatRepository;
import backend.academy.linktracker.scrapper.repository.jpa.JpaLinkRepository;
import backend.academy.linktracker.scrapper.repository.jpa.JpaTagRepository;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@ConditionalOnProperty(name = "access-type", havingValue = "ORM")
public class OrmLinkRepository implements LinkRepository {

    private final JpaLinkRepository linkRepo;
    private final JpaChatRepository chatRepo;
    private final JpaTagRepository tagRepo;

    public OrmLinkRepository(JpaLinkRepository linkRepo, JpaChatRepository chatRepo, JpaTagRepository tagRepo) {
        this.linkRepo = linkRepo;
        this.chatRepo = chatRepo;
        this.tagRepo = tagRepo;
    }

    @Override
    @Transactional
    public void add(Long chatId, String url, List<String> tags) {

        ChatEntity chat = chatRepo.findById(chatId).orElseThrow(() -> new RuntimeException("Chat not found"));

        LinkEntity link = linkRepo.findByUrl(url).orElseGet(() -> linkRepo.save(new LinkEntity(url)));

        if (tags != null) {
            for (String tagName : tags) {

                TagEntity tag = tagRepo.findByName(tagName).orElseGet(() -> tagRepo.save(new TagEntity(tagName)));

                if (link.getTags().stream().noneMatch(t -> t.getName().equals(tagName))) {
                    link.getTags().add(tag);
                }
            }
        }

        if (!chat.getLinks().contains(link)) {
            chat.getLinks().add(link);
            link.getChats().add(chat);
        }
    }

    @Override
    public List<LinkResponse> getLinks(Long chatId) {
        return linkRepo.findAllByChatId(chatId).stream().map(this::map).toList();
    }

    @Override
    @Transactional
    public void remove(Long chatId, String url) {

        LinkEntity link = linkRepo.findByUrl(url).orElseThrow(() -> new RuntimeException("Link not found"));

        ChatEntity chat = chatRepo.findById(chatId).orElseThrow(() -> new RuntimeException("Chat not found"));

        chat.getLinks().remove(link);
        link.getChats().remove(chat);

        if (link.getChats().isEmpty()) {
            linkRepo.delete(link);
        }
    }

    @Override
    public List<LinkResponse> getAllLinks() {
        return linkRepo.findAll().stream().map(this::map).toList();
    }

    @Override
    public List<Long> findChatsByUrl(String url) {
        return linkRepo.findChatIdsByUrl(url);
    }

    private LinkResponse map(LinkEntity link) {
        return new LinkResponse(
                link.getId(),
                link.getUrl(),
                link.getTags().stream().map(TagEntity::getName).toList(),
                List.of());
    }
}
