package backend.academy.linktracker.scrapper.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.cash.CacheService;
import backend.academy.linktracker.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.LinkNotFoundException;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkServiceTest {

    @Mock
    private ChatRepository chatRepository;

    @Mock
    private LinkRepository linkRepository;

    @Mock
    private CacheService cacheService;

    @InjectMocks
    private LinkService linkService;

    private final Long CHAT_ID = 1L;
    private final String URL = "https://github.com/test/repo";
    private final List<String> TAGS = List.of("java", "spring");

    @Test
    void shouldAddLink() {
        when(chatRepository.exists(CHAT_ID)).thenReturn(true);
        when(linkRepository.getLinks(CHAT_ID)).thenReturn(List.of());

        AddLinkRequest request = new AddLinkRequest(URL, TAGS, List.of());

        LinkResponse response = linkService.addLink(CHAT_ID, request);

        assertEquals(URL, response.url());
        assertEquals(TAGS, response.tags());
        verify(linkRepository).add(CHAT_ID, URL, TAGS);
    }

    @Test
    void shouldThrowExceptionWhenChatNotRegistered() {
        when(chatRepository.exists(CHAT_ID)).thenReturn(false);

        AddLinkRequest request = new AddLinkRequest(URL, TAGS, List.of());

        assertThrows(ChatNotFoundException.class, () -> linkService.addLink(CHAT_ID, request));

        verify(linkRepository, never()).add(any(), any(), any());
    }

    @Test
    void shouldThrowExceptionWhenLinkAlreadyExists() {
        when(chatRepository.exists(CHAT_ID)).thenReturn(true);

        LinkResponse existingLink = new LinkResponse(1L, URL, TAGS, List.of());
        when(linkRepository.getLinks(CHAT_ID)).thenReturn(List.of(existingLink));

        AddLinkRequest request = new AddLinkRequest(URL, TAGS, List.of());

        assertThrows(LinkAlreadyExistsException.class, () -> linkService.addLink(CHAT_ID, request));

        verify(linkRepository, never()).add(any(), any(), any());
    }

    @Test
    void shouldRemoveLink() {
        when(chatRepository.exists(CHAT_ID)).thenReturn(true);

        LinkResponse existingLink = new LinkResponse(1L, URL, TAGS, List.of());
        when(linkRepository.getLinks(CHAT_ID)).thenReturn(List.of(existingLink));

        RemoveLinkRequest request = new RemoveLinkRequest(URL);

        LinkResponse response = linkService.removeLink(CHAT_ID, request);

        assertEquals(URL, response.url());
        verify(linkRepository).remove(CHAT_ID, URL);
    }

    @Test
    void shouldThrowExceptionWhenRemovingNonExistentLink() {
        when(chatRepository.exists(CHAT_ID)).thenReturn(true);
        when(linkRepository.getLinks(CHAT_ID)).thenReturn(List.of());

        RemoveLinkRequest request = new RemoveLinkRequest(URL);
        assertThrows(LinkNotFoundException.class, () -> linkService.removeLink(CHAT_ID, request));

        verify(linkRepository, never()).remove(any(), any());
    }

    @Test
    void shouldThrowExceptionWhenRemovingFromNonExistentChat() {
        when(chatRepository.exists(CHAT_ID)).thenReturn(false);

        RemoveLinkRequest request = new RemoveLinkRequest(URL);
        assertThrows(ChatNotFoundException.class, () -> linkService.removeLink(CHAT_ID, request));

        verify(linkRepository, never()).remove(any(), any());
    }

    @Test
    void shouldListLinks() {
        List<LinkResponse> expectedLinks = List.of(new LinkResponse(1L, URL, TAGS, List.of()));
        when(linkRepository.getLinks(CHAT_ID)).thenReturn(expectedLinks);

        var response = linkService.listLinks(CHAT_ID);

        assertEquals(1, response.size());
        assertEquals(expectedLinks, response.links());
    }
}
