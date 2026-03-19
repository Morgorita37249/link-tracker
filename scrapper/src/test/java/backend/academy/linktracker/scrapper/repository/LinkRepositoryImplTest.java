/*package backend.academy.linktracker.scrapper.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.scrapper.dto.LinkResponse;
import java.util.List;
import org.junit.jupiter.api.Test;

class LinkRepositoryImplTest {

    @Test
    void shouldAddAndGetLinks() {

        LinkRepositoryImpl repo = new LinkRepositoryImpl();

        var link = new LinkResponse(1L, "https://github.com/a/b", List.of(), List.of());

        repo.add(1L, link);

        var result = repo.getLinks(1L);

        assertEquals(1, result.size());
        assertEquals("https://github.com/a/b", result.get(0).url());
    }

    @Test
    void shouldRemoveLink() {

        LinkRepositoryImpl repo = new LinkRepositoryImpl();

        var link = new LinkResponse(1L, "https://github.com/a/b", List.of(), List.of());

        repo.add(1L, link);

        repo.remove(1L, "https://github.com/a/b");

        assertTrue(repo.getLinks(1L).isEmpty());
    }

    @Test
    void shouldFindChatsByUrl() {

        LinkRepositoryImpl repo = new LinkRepositoryImpl();

        var link = new LinkResponse(1L, "https://github.com/a/b", List.of(), List.of());

        repo.add(1L, link);

        var chats = repo.findChatsByUrl("https://github.com/a/b");

        assertEquals(List.of(1L), chats);
    }
}
*/
