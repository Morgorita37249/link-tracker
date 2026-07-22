package backend.academy.linktracker.bot.service.commands;

public interface CommandHandler {
    String command();

    String description();

    String handle(Long chatId, String args);
}
