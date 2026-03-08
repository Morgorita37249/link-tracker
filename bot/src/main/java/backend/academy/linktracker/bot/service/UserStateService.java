package backend.academy.linktracker.bot.service;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserStateService {

    private final Map<Long, UserState> states = new ConcurrentHashMap<>();

    private final Map<Long, String> tempLinks = new ConcurrentHashMap<>();

    public UserState getState(Long chatId) {
        return states.getOrDefault(chatId, UserState.IDLE);
    }

    public void setState(Long chatId, UserState state) {
        states.put(chatId, state);
    }

    public void setTempLink(Long chatId, String link) {
        tempLinks.put(chatId, link);
    }

    public String getTempLink(Long chatId) {
        return tempLinks.get(chatId);
    }

    public void clear(Long chatId) {
        states.remove(chatId);
        tempLinks.remove(chatId);
    }
}
