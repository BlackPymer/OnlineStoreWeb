package online_store_web.servlets.cart;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import online_store_web.exceptions.order.OrderCreatingException;
import online_store_web.services.OrderService;
import online_store_web.services.cart.Cart;
import online_store_web.testsupport.HttpMocks;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class CheckoutServletTest {
    private OrderService orderService;
    private CheckoutServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private StringWriter body;

    @BeforeEach
    void setUp() throws Exception {
        orderService = mock(OrderService.class);
        servlet = new CheckoutServlet(orderService);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = HttpMocks.mockSession();
        HttpMocks.attachSession(request, session);
        body = HttpMocks.attachWriter(response);
    }

    @Test
    void missingTokenSends400AndDoesNotCallService() throws Exception {
        when(request.getParameter("token")).thenReturn(null);

        servlet.doPost(request, response);

        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        verify(response).setContentType("text/plain");
        verify(response).setCharacterEncoding("UTF-8");
        assertEquals("Token is required", body.toString());
        verifyNoInteractions(orderService);
    }

    @Test
    void emptyCartSends411AndDoesNotCallService() throws Exception {
        when(request.getParameter("token")).thenReturn("token");

        servlet.doPost(request, response);

        verify(response).setStatus(HttpServletResponse.SC_LENGTH_REQUIRED);
        verify(response).setContentType("text/plain");
        assertEquals("Cart is empty", body.toString());
        verifyNoInteractions(orderService);
    }

    @Test
    void orderCreatingErrorSends400WithMessage() throws Exception {
        when(request.getParameter("token")).thenReturn("token");
        Cart cart = new Cart();
        session.setAttribute("cart", cart);
        doThrow(new OrderCreatingException("Не удалось создать заказ", new RuntimeException()))
                .when(orderService).createOrdersFromCart(cart, "token");

        servlet.doPost(request, response);

        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        verify(response).setContentType("text/plain");
        verify(response).setCharacterEncoding("UTF-8");
        assertEquals("Не удалось создать заказ", body.toString());
        verify(response, never()).sendRedirect(anyString());
    }

    @Test
    void successfulCheckoutRedirectsToSuccessPage() throws Exception {
        when(request.getParameter("token")).thenReturn("token");
        Cart cart = new Cart();
        session.setAttribute("cart", cart);

        servlet.doPost(request, response);

        verify(orderService).createOrdersFromCart(cart, "token");
        verify(response).sendRedirect("order_success.jsp");
    }
}
