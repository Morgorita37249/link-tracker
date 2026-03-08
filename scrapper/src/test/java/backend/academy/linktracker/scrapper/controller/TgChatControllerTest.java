package backend.academy.linktracker.scrapper.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import backend.academy.linktracker.scrapper.repository.ChatRepository;
import org.junit.jupiter.api.Test;

class TgChatControllerTest {

    @Test
    void shouldRegisterChat() {

        ChatRepository repo = new ChatRepository();
        TgChatController controller = new TgChatController(repo);

        var response = controller.register(1L);

        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void shouldDeleteChat() {

        ChatRepository repo = new ChatRepository();
        repo.add(1L);

        TgChatController controller = new TgChatController(repo);

        var response = controller.delete(1L);

        assertEquals(200, response.getStatusCode().value());
    }
}
