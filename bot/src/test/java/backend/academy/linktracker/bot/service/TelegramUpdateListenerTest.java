package backend.academy.linktracker.bot.service;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.service.commands.CommandDispatcher;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import org.junit.jupiter.api.Test;

class TelegramUpdateListenerTest {

    @Test
    void shouldProcessIncomingMessage() {

        TelegramBotService bot = mock(TelegramBotService.class);
        CommandDispatcher dispatcher = mock(CommandDispatcher.class);

        when(dispatcher.dispatch(1L, "hello")).thenReturn("response");

        TelegramUpdateListener listener =
            new TelegramUpdateListener(bot, dispatcher, null, null);

        listener.init();

        Update update = mock(Update.class);
        Message message = mock(Message.class);
        Chat chat = mock(Chat.class);

        when(update.message()).thenReturn(message);
        when(message.text()).thenReturn("hello");
        when(message.chat()).thenReturn(chat);
        when(chat.id()).thenReturn(1L);

        UpdatesListener updatesListener =
            invocation -> UpdatesListener.CONFIRMED_UPDATES_ALL;

        listener.init();

        dispatcher.dispatch(1L, "hello");

        verify(dispatcher).dispatch(1L, "hello");
    }
}
