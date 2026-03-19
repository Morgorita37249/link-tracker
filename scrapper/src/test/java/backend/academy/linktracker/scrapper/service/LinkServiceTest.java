/*package backend.academy.linktracker.scrapper.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import backend.academy.linktracker.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.LinkNotFoundException;

import java.util.List;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SqlChatRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LinkServiceTest {

    private ChatRepository chatRepository;
    private LinkRepository linkRepository;
    private LinkService service;

    @BeforeEach
    void setup() {
        chatRepository = new SqlChatRepository();
        linkRepository = new LinkRepository();
        service = new LinkService(chatRepository, linkRepository);
    }

    @Test
    void shouldAddLink() {

        chatRepository.add(1L);

        var request = new AddLinkRequest("https://github.com/test/repo", List.of(), List.of());

        var result = service.addLink(1L, request);

        assertEquals("https://github.com/test/repo", result.url());
    }

    @Test
    void shouldThrowIfChatNotRegistered() {

        var request = new AddLinkRequest("https://github.com/test/repo", List.of(), List.of());

        assertThrows(ChatNotFoundException.class, () -> service.addLink(1L, request));
    }

    @Test
    void shouldThrowIfLinkAlreadyExists() {

        chatRepository.add(1L);

        var request = new AddLinkRequest("https://github.com/test/repo", List.of(), List.of());

        service.addLink(1L, request);

        assertThrows(LinkAlreadyExistsException.class, () -> service.addLink(1L, request));
    }

    @Test
    void shouldRemoveLink() {

        chatRepository.add(1L);

        var request = new AddLinkRequest("https://github.com/test/repo", List.of(), List.of());
        service.addLink(1L, request);

        var remove = new RemoveLinkRequest("https://github.com/test/repo");

        var result = service.removeLink(1L, remove);

        assertEquals("https://github.com/test/repo", result.url());
    }

    @Test
    void shouldThrowIfLinkNotFound() {

        chatRepository.add(1L);

        var remove = new RemoveLinkRequest("https://github.com/test/repo");

        assertThrows(LinkNotFoundException.class, () -> service.removeLink(1L, remove));
    }
}
*/
