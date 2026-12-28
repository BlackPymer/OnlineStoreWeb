package online_store_web.servlets.cart;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import online_store_web.dto.cart.CartProductList;
import online_store_web.exceptions.OnlineStoreWebException;
import online_store_web.exceptions.cart.CartException;
import online_store_web.services.cart.CartService;
import online_store_web.services.cart.Cart;

import java.io.IOException;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {
    private final CartService cartService = new CartService();

    private void exceptionInWork(HttpServletResponse response, OnlineStoreWebException e) throws IOException {
        response.setStatus(401);
        response.getWriter().write(e.getMessage());
    }

    private void showCart(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Cart cart = (Cart) request.getSession().getAttribute("cart");
        try {
            CartProductList result = cartService.showCart(cart);
            //TODO redirect
        } catch (CartException e) {
            exceptionInWork(response, e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        switch (pathInfo) {
            case null -> showCart(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // TODO: check the pathInfo and implement everything required
    }

}
