package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.service.TelegramBotService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/updates")
public class UpdateController {

    private final TelegramBotService bot;

    public UpdateController(TelegramBotService bot) {
        this.bot = bot;
    }

    @PostMapping
    public void update(@RequestBody LinkUpdate update) {

        for (Long chatId : update.tgChatIds()) {

            String message = "Update for link:\n" + update.url() + "\n" + update.description();

            bot.sendMessage(chatId, message);
        }
    }
}
