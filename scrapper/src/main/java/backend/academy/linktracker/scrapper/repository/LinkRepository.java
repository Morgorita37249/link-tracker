package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.dto.LinkResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class LinkRepository {
    private final Map<Long, List<LinkResponse>> storage = new HashMap<>();
    private final Map<String, List<Long>> urlToChats = new HashMap<>();

    public void add(Long chatId, LinkResponse link) {
        storage.computeIfAbsent(chatId, k -> new ArrayList<>()).add(link);

        urlToChats.computeIfAbsent(link.url(), k -> new ArrayList<>()).add(chatId);
    }

    public List<LinkResponse> getLinks(Long chatId) {
        return storage.getOrDefault(chatId, List.of());
    }

    public List<LinkResponse> getAllLinks() {
        return storage.values().stream().flatMap(List::stream).collect(Collectors.toList());
    }

    public List<Long> findChatsByUrl(String url) {
        return urlToChats.getOrDefault(url, List.of());
    }

    public void remove(Long chatId, String url) {
        List<LinkResponse> links = storage.get(chatId);
        if (links != null) {
            links.removeIf(l -> l.url().equals(url));
        }

        List<Long> chats = urlToChats.get(url);
        if (chats != null) {
            chats.remove(chatId);
            if (chats.isEmpty()) {
                urlToChats.remove(url);
            }
        }
    }
}
