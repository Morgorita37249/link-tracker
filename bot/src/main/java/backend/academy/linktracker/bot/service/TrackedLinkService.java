package backend.academy.linktracker.bot.service;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class TrackedLinkService {
    private final Map<Long, Set<String>> links = new ConcurrentHashMap<>();

    public void addLink(Long chatId, String link) {
        links.computeIfAbsent(chatId, id -> new HashSet<>()).add(link);
    }

    public void removeLink(Long chatId, String link) {
        Set<String> userLinks = links.get(chatId);

        if (userLinks != null) {
            userLinks.remove(link);
        }
    }

    public Set<String> getLinks(Long chatId) {
        return links.getOrDefault(chatId, Set.of());
    }
}
