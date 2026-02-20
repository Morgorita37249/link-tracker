package backend.academy.linktracker.bot.service.commands;

public interface CommandHandler {
    String command();

    String description();

    String handle(String args);
}
