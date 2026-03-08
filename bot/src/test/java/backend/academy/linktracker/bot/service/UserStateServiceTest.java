package backend.academy.linktracker.bot.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class UserStateServiceTest {

    private final UserStateService service = new UserStateService();

    @Test
    void shouldReturnIdleByDefault() {
        assertEquals(UserState.IDLE, service.getState(1L));
    }

    @Test
    void shouldChangeState() {
        service.setState(1L, UserState.WAITING_LINK);

        assertEquals(UserState.WAITING_LINK, service.getState(1L));
    }

    @Test
    void shouldStoreTempLink() {
        service.setTempLink(1L, "https://github.com/test/repo");

        assertEquals("https://github.com/test/repo", service.getTempLink(1L));
    }

    @Test
    void shouldClearState() {
        service.setState(1L, UserState.WAITING_LINK);
        service.setTempLink(1L, "link");

        service.clear(1L);

        assertEquals(UserState.IDLE, service.getState(1L));
        assertNull(service.getTempLink(1L));
    }
}
