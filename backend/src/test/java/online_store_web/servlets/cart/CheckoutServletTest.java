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

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CheckoutServletTest {
    private OrderService orderService;
    private CheckoutServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;

    @BeforeEach
    void setUp() {
        orderService = mock(OrderService.class);
        servlet = new CheckoutServlet(orderService);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = HttpMocks.mockSession();
        HttpMocks.attachSession(request, session);
        when(request.getContextPath()).thenReturn("");
    }

    @Test
    void successfulCheckoutClearsCartAndRedirectsToOrderPage() throws Exception {
        Cart cart = new Cart();
        session.setAttribute("cart", cart);
        when(request.getParameter("buyerName")).thenReturn("Алиса");
        when(request.getParameter("email")).thenReturn("alice@example.com");
        when(orderService.createOrder(cart, "Алиса", "alice@example.com")).thenReturn(42L);

        servlet.doPost(request, response);

        verify(orderService).createOrder(cart, "Алиса", "alice@example.com");
        assertNull(session.getAttribute("cart"));
        verify(response).setStatus(HttpServletResponse.SC_SEE_OTHER);
        verify(response).setHeader("Location", "/orders/42");
    }

    @Test
    void checkoutErrorKeepsCartAndRedirectsBackToCartWithForm() throws Exception {
        Cart cart = new Cart();
        session.setAttribute("cart", cart);
        when(request.getParameter("buyerName")).thenReturn("Алиса");
        when(request.getParameter("email")).thenReturn("abc");
        when(orderService.createOrder(cart, "Алиса", "abc"))
                .thenThrow(new OrderCreatingException("неверный email"));

        servlet.doPost(request, response);

        assertSame(cart, session.getAttribute("cart"));
        verify(session).setAttribute("errors", List.of("неверный email"));
        Map<String, String> expectedForm = Map.of("buyerName", "Алиса", "email", "abc");
        verify(session).setAttribute("form", expectedForm);
        verify(response).setStatus(HttpServletResponse.SC_SEE_OTHER);
        verify(response).setHeader("Location", "/cart");
    }

    @Test
    void nullFormParametersAreStoredAsEmptyStrings() throws Exception {
        when(request.getParameter("buyerName")).thenReturn(null);
        when(request.getParameter("email")).thenReturn(null);
        when(orderService.createOrder(null, null, null))
                .thenThrow(new OrderCreatingException("корзина пуста"));

        servlet.doPost(request, response);

        verify(session).setAttribute("errors", List.of("корзина пуста"));
        verify(session).setAttribute("form", Map.of("buyerName", "", "email", ""));
        verify(response).setHeader("Location", "/cart");
    }
}
