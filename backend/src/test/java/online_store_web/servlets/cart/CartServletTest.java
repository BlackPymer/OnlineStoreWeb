package online_store_web.servlets.cart;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import online_store_web.dto.cart.CartProductDto;
import online_store_web.dto.cart.CartProductList;
import online_store_web.dto.cart.CartRequestData;
import online_store_web.exceptions.cart.CartException;
import online_store_web.services.cart.Cart;
import online_store_web.services.cart.CartService;
import online_store_web.testsupport.HttpMocks;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.StringWriter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class CartServletTest {
    private static final String MISSING_MESSAGE =
            "некоторые товары больше не продаются и убраны из корзины";

    private CartService cartService;
    private CartServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;
    private StringWriter body;

    @BeforeEach
    void setUp() throws Exception {
        cartService = mock(CartService.class);
        servlet = new CartServlet(cartService);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = HttpMocks.mockSession();
        HttpMocks.attachSession(request, session);
        dispatcher = mock(RequestDispatcher.class);
        body = HttpMocks.attachWriter(response);
    }

    @Test
    void getCartEmptyCreatesCartAndForwardsToJsp() throws Exception {
        when(request.getPathInfo()).thenReturn(null);
        when(cartService.showCart(any(Cart.class)))
                .thenReturn(new CartProductList(List.of(), "0.00 руб.", false));
        when(request.getRequestDispatcher("/WEB-INF/cart/cart.jsp")).thenReturn(dispatcher);

        servlet.doGet(request, response);

        verify(session).setAttribute(eq("cart"), any(Cart.class));
        verify(request).setAttribute("cartEmpty", true);
        verify(request).setAttribute("items", List.of());
        verify(request).setAttribute("totalFormatted", "0.00 руб.");
        verify(request).setAttribute("errors", List.of());
        verify(request).setAttribute("flash", null);

        Map<String, String> expectedForm = new LinkedHashMap<>();
        expectedForm.put("buyerName", "");
        expectedForm.put("email", "");
        verify(request).setAttribute("form", expectedForm);
        verify(dispatcher).forward(request, response);
    }

    @Test
    void getCartShowsRemovedProductsMessageAndFlashErrorsForm() throws Exception {
        Cart cart = new Cart();
        session.setAttribute("cart", cart);
        session.setAttribute("flash", "Старое сообщение");
        session.setAttribute("errors", List.of("Ошибка 1"));
        Map<String, String> savedForm = Map.of("buyerName", "Алиса", "email", "alice@example.com");
        session.setAttribute("form", savedForm);
        CartProductDto item = new CartProductDto(1L, "Мышь", "25.00 руб.", 3, "75.00 руб.");
        CartProductList result = new CartProductList(List.of(item), "75.00 руб.", true);
        when(request.getPathInfo()).thenReturn(null);
        when(cartService.showCart(cart)).thenReturn(result);
        when(request.getRequestDispatcher("/WEB-INF/cart/cart.jsp")).thenReturn(dispatcher);

        servlet.doGet(request, response);

        verify(request).setAttribute("cartEmpty", false);
        verify(request).setAttribute("items", List.of(item));
        verify(request).setAttribute("totalFormatted", "75.00 руб.");
        verify(request).setAttribute("errors", List.of("Ошибка 1"));
        verify(request).setAttribute("flash", "Старое сообщение " + MISSING_MESSAGE);
        verify(request).setAttribute("form", savedForm);
        assertNull(session.getAttribute("flash"));
        assertNull(session.getAttribute("errors"));
        assertNull(session.getAttribute("form"));
        verify(dispatcher).forward(request, response);
    }

    @Test
    void getCartServiceErrorWrites500() throws Exception {
        Cart cart = new Cart();
        session.setAttribute("cart", cart);
        when(request.getPathInfo()).thenReturn(null);
        when(cartService.showCart(cart)).thenThrow(new CartException("Не удалось загрузить корзину", new RuntimeException()));

        servlet.doGet(request, response);

        verify(response).setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        verify(response).setContentType("text/html; charset=UTF-8");
        assertEquals("Не удалось загрузить корзину", body.toString());
    }

    @Test
    void getUnknownPathSends404() throws Exception {
        when(request.getPathInfo()).thenReturn("/other");

        servlet.doGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_NOT_FOUND);
        verifyNoInteractions(cartService);
    }

    @Test
    void addToCartCallsServiceAndSetsFlash() throws Exception {
        when(request.getPathInfo()).thenReturn("add");
        when(request.getParameter("productId")).thenReturn("5");
        when(request.getParameter("quantity")).thenReturn("3");

        servlet.doPost(request, response);

        ArgumentCaptor<CartRequestData> captor = ArgumentCaptor.forClass(CartRequestData.class);
        verify(cartService).addToCart(captor.capture());
        assertEquals(5L, captor.getValue().productId());
        assertEquals(3, captor.getValue().quantity());
        assertNotNull(captor.getValue().cart());
        verify(request).setAttribute("flash", "Item added to cart.");
    }

    @Test
    void addToCartErrorWrites500() throws Exception {
        when(request.getPathInfo()).thenReturn("add");
        when(request.getParameter("productId")).thenReturn("5");
        when(request.getParameter("quantity")).thenReturn("3");
        doThrow(new CartException("Товара с ID 5 больше нет в продаже", new RuntimeException()))
                .when(cartService).addToCart(any());

        servlet.doPost(request, response);

        verify(response).setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        assertEquals("Товара с ID 5 больше нет в продаже", body.toString());
    }

    @Test
    void updateCartCallsServiceAndSetsFlash() throws Exception {
        when(request.getPathInfo()).thenReturn("update");
        when(request.getParameter("productId")).thenReturn("5");
        when(request.getParameter("quantity")).thenReturn("7");

        servlet.doPost(request, response);

        ArgumentCaptor<CartRequestData> captor = ArgumentCaptor.forClass(CartRequestData.class);
        verify(cartService).updateCart(captor.capture());
        assertEquals(5L, captor.getValue().productId());
        assertEquals(7, captor.getValue().quantity());
        verify(request).setAttribute("flash", "Item updated.");
    }

    @Test
    void removeCartCallsServiceAndSetsFlash() throws Exception {
        when(request.getPathInfo()).thenReturn("remove");
        when(request.getParameter("productId")).thenReturn("5");
        when(request.getParameter("quantity")).thenReturn("1");

        servlet.doPost(request, response);

        ArgumentCaptor<CartRequestData> captor = ArgumentCaptor.forClass(CartRequestData.class);
        verify(cartService).removeCart(captor.capture());
        assertEquals(5L, captor.getValue().productId());
        verify(request).setAttribute("flash", "Item removed from cart.");
    }

    @Test
    void invalidProductIdOrQuantityWrites500() throws Exception {
        when(request.getPathInfo()).thenReturn("add");
        when(request.getParameter("productId")).thenReturn("abc");
        when(request.getParameter("quantity")).thenReturn("1");

        servlet.doPost(request, response);

        verify(response).setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        assertEquals("Invalid product id or quantity", body.toString());
    }

    @Test
    void postUnknownPathSends404() throws Exception {
        when(request.getPathInfo()).thenReturn("other");

        servlet.doPost(request, response);

        verify(response).sendError(HttpServletResponse.SC_NOT_FOUND);
        verifyNoInteractions(cartService);
    }
}
