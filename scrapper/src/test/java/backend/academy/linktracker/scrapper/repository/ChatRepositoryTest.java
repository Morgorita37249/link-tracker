package backend.academy.linktracker.scrapper.repository;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ChatRepositoryTest {

    @Test
    void shouldAddChat() {

        ChatRepository repo = new ChatRepository();

        repo.add(1L);

        assertTrue(repo.exists(1L));
    }

    @Test
    void shouldRemoveChat() {

        ChatRepository repo = new ChatRepository();

        repo.add(1L);
        repo.remove(1L);

        assertFalse(repo.exists(1L));
    }
}
