package backend.academy.linktracker.bot.service.commands;

import backend.academy.linktracker.bot.service.UserState;
import backend.academy.linktracker.bot.service.UserStateService;
import org.springframework.stereotype.Component;

@Component
public class TrackCommand implements CommandHandler {

    private final UserStateService stateService;

    public TrackCommand(UserStateService stateService) {
        this.stateService = stateService;
    }

    @Override
    public String command() {
        return "/track";
    }

    @Override
    public String description() {
        return "Начать отслеживание ссылки";
    }

    @Override
    public String handle(Long chatId, String args) {
        stateService.setState(chatId, UserState.WAITING_LINK);
        return "Отправьте ссылку для отслеживания";
    }
}
