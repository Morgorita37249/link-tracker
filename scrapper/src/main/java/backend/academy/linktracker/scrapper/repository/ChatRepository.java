package backend.academy.linktracker.scrapper.repository;

import java.util.HashSet;
import java.util.Set;
import org.springframework.stereotype.Repository;

@Repository
public class ChatRepository {

    private final Set<Long> chats = new HashSet<>();

    public void add(Long chatID) {
        chats.add(chatID);
    }

    public void remove(Long chatID) {
        chats.remove(chatID);
    }

    public boolean exists(Long chatId) {
        return chats.contains(chatId);
    }
}
