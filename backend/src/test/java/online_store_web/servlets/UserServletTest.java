package online_store_web.servlets;

import online_store_web.exceptions.OnlineStoreWebException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserServletTest {

    @Test
    void getUserIsNotImplementedYet() {
        UserServlet servlet = new UserServlet();

        OnlineStoreWebException ex = assertThrows(OnlineStoreWebException.class,
                () -> servlet.doGet(null, null));

        assertEquals("Not implemented yet", ex.getMessage());
    }
}
