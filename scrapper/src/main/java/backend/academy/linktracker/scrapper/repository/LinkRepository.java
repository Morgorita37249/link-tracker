package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.dto.LinkResponse;
import java.util.List;

public interface LinkRepository {
    void remove(Long chatId, String url);

    List<LinkResponse> getLinks(Long chatId);

    void add(Long chatId, String url, List<String> tags);

    List<Long> findChatsByUrl(String url);

    List<LinkResponse> getAllLinks();
}
