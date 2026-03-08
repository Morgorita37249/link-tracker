package backend.academy.linktracker.bot.service.commands;

import backend.academy.linktracker.bot.service.UserState;
import backend.academy.linktracker.bot.service.UserStateService;
import org.springframework.stereotype.Component;

@Component
public class CancelCommand implements CommandHandler {

    private final UserStateService stateService;

    public CancelCommand(UserStateService stateService) {
        this.stateService = stateService;
    }

    @Override
    public String command() {
        return "/cancel";
    }

    @Override
    public String description() {
        return "Отменить текущую операцию";
    }

    @Override
    public String handle(Long chatId, String args) {
        UserState currentState = stateService.getState(chatId);

        if (currentState == UserState.IDLE) {
            return "Нет активной операции для отмены";
        }

        stateService.clear(chatId);

        String message =
                switch (currentState) {
                    case WAITING_LINK, WAITING_TAGS -> "Добавление ссылки отменено";
                    case WAITING_UNTRACK_LINK -> "Удаление ссылки отменено";
                    default -> "Операция отменена";
                };

        return message;
    }
}
