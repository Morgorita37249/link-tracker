package backend.academy.linktracker.scrapper.repository;

public interface ChatRepository {
    void add(Long chatId);

    void remove(Long chatId);

    boolean exists(Long chatId);
}
