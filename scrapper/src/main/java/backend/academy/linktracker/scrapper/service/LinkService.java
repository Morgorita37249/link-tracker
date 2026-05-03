package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.cash.CacheService;
import backend.academy.linktracker.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.LinkNotFoundException;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class LinkService {

    private final ChatRepository chatRepository;
    private final LinkRepository linkRepository;
    private final CacheService cacheService;
    private final AtomicLong idGenerator = new AtomicLong();

    public LinkService(ChatRepository chatRepository, LinkRepository linkRepository,
                       CacheService cacheService) {
        this.chatRepository = chatRepository;
        this.linkRepository = linkRepository;
        this.cacheService = cacheService;
    }

    public LinkResponse addLink(Long chatId, AddLinkRequest request) {
        log.info("Add link request: chatId={}, url={}", chatId, request.link());

        if (!chatRepository.exists(chatId)) {
            throw new ChatNotFoundException("Chat not registered");
        }

        List<LinkResponse> existing = linkRepository.getLinks(chatId);
        boolean alreadyExists = existing.stream().anyMatch(link -> link.url().equals(request.link()));

        if (alreadyExists) {
            log.warn("Link already exists: chatId={}, url={}", chatId, request.link());
            throw new LinkAlreadyExistsException("Link already tracked");
        }

        linkRepository.add(chatId, request.link(), request.tags());
        cacheService.evict(chatId);
        log.info("Link added: chatId={}, url={}", chatId, request.link());
        return new LinkResponse(
                null,
                request.link(),
                request.tags() != null ? request.tags() : List.of(),
                request.filters() != null ? request.filters() : List.of());
    }

    public LinkResponse removeLink(Long chatId, RemoveLinkRequest request) {
        log.info("Remove link request: chatId={}, url={}", chatId, request.link());

        if (!chatRepository.exists(chatId)) {
            throw new ChatNotFoundException("Chat not registered");
        }

        List<LinkResponse> existing = linkRepository.getLinks(chatId);
        boolean exists = existing.stream().anyMatch(link -> link.url().equals(request.link()));

        if (!exists) {
            log.warn("Link not found: chatId={}, url={}", chatId, request.link());
            throw new LinkNotFoundException("Link not found");
        }

        linkRepository.remove(chatId, request.link());
        cacheService.evict(chatId);

        log.info("Link removed: chatId={}, url={}", chatId, request.link());
        return new LinkResponse(null, request.link(), List.of(), List.of());
    }

    public ListLinksResponse listLinks(Long chatId) {
        ListLinksResponse cached = cacheService.get(chatId, ListLinksResponse.class);
        if (cached != null) {
            return cached;
        }

        List<LinkResponse> links = linkRepository.getLinks(chatId);
        ListLinksResponse response = new ListLinksResponse(links, links.size());

        cacheService.put(chatId, response);

        return response;
    }

    private static final Logger log = LoggerFactory.getLogger(LinkService.class);
}
