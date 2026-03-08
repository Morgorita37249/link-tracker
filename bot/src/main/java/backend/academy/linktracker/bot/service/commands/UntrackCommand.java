package backend.academy.linktracker.bot.service.commands;

import backend.academy.linktracker.bot.service.UserState;
import backend.academy.linktracker.bot.service.UserStateService;
import org.springframework.stereotype.Component;

@Component
public class UntrackCommand implements CommandHandler {

    private final UserStateService stateService;

    public UntrackCommand(UserStateService stateService) {
        this.stateService = stateService;
    }

    @Override
    public String command() {
        return "/untrack";
    }

    @Override
    public String description() {
        return "Прекратить отслеживание ссылки";
    }

    @Override
    public String handle(Long chatId, String args) {
        UserState currentState = stateService.getState(chatId);

        // Если пользователь уже в каком-то диалоге, сначала отменяем его
        if (currentState != UserState.IDLE) {
            stateService.clear(chatId);
        }

        stateService.setState(chatId, UserState.WAITING_UNTRACK_LINK);
        return "Отправьте ссылку, которую хотите перестать отслеживать";
    }
}
