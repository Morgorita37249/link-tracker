package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.LinkNotFoundException;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import org.springframework.stereotype.Service;

@Service
public class LinkService {

    private final ChatRepository chatRepository;
    private final LinkRepository linkRepository;

    private final AtomicLong idGenerator = new AtomicLong();

    public LinkService(ChatRepository chatRepository, LinkRepository linkRepository) {
        this.chatRepository = chatRepository;
        this.linkRepository = linkRepository;
    }

    public LinkResponse addLink(Long chatId, AddLinkRequest request) {
        if (!chatRepository.exists(chatId)) {
            throw new ChatNotFoundException("Chat not registered");
        }

        List<LinkResponse> existing = linkRepository.getLinks(chatId);
        boolean alreadyExists = existing.stream().anyMatch(link -> link.url().equals(request.link()));

        if (alreadyExists) {
            throw new LinkAlreadyExistsException("Link already tracked");
        }

        LinkResponse link = new LinkResponse(
                idGenerator.incrementAndGet(),
                request.link(),
                request.tags() != null ? request.tags() : List.of(),
                request.filters() != null ? request.filters() : List.of());

        linkRepository.add(chatId, request.link(), request.tags());
        return link;
    }

    public LinkResponse removeLink(Long chatId, RemoveLinkRequest request) {
        if (!chatRepository.exists(chatId)) {
            throw new ChatNotFoundException("Chat not registered");
        }

        List<LinkResponse> existing = linkRepository.getLinks(chatId);
        boolean exists = existing.stream().anyMatch(link -> link.url().equals(request.link()));

        if (!exists) {
            throw new LinkNotFoundException("Link not found");
        }

        linkRepository.remove(chatId, request.link());
        return new LinkResponse(null, request.link(), List.of(), List.of());
    }

    public ListLinksResponse listLinks(Long chatId) {
        List<LinkResponse> links = linkRepository.getLinks(chatId);
        return new ListLinksResponse(links, links.size());
    }
}
