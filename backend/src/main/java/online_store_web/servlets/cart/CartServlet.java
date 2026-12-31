package online_store_web.servlets.cart;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import online_store_web.dto.cart.CartProductList;
import online_store_web.dto.cart.CartRequestData;
import online_store_web.exceptions.OnlineStoreWebException;
import online_store_web.exceptions.cart.CartException;
import online_store_web.services.cart.CartService;
import online_store_web.services.cart.Cart;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {
    private static final String MISSING_PRODUCTS_MESSAGE =
            "некоторые товары больше не продаются и убраны из корзины";

    private final CartService cartService;

    public CartServlet() {
        this(new CartService());
    }

    public CartServlet(CartService cartService) {
        this.cartService = cartService;
    }

    private void exceptionInWork(HttpServletResponse response, OnlineStoreWebException e) throws IOException {
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        response.setContentType("text/html; charset=UTF-8");
        response.getWriter().write(e.getMessage());
    }

    private CartRequestData getCartAndProduct(HttpServletRequest request, HttpServletResponse response) throws IOException {
        long productId = 0;
        int quantity = 0;
        try {
            productId = Long.parseLong(request.getParameter("productId"));
            quantity = Integer.parseInt(request.getParameter("quantity"));
        } catch (NumberFormatException e) {
            exceptionInWork(response, new CartException("Invalid product id or quantity", e));
        }
        Cart cart = (Cart) request.getSession().getAttribute("cart");
        if (cart == null) {
            cart = new Cart();
            request.getSession().setAttribute("cart", cart);
        }
        return new CartRequestData(cart, productId, quantity);
    }

    private void showCart(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        HttpSession session = request.getSession();
        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null) {
            cart = new Cart();
            session.setAttribute("cart", cart);
        }

        try {
            CartProductList result = cartService.showCart(cart);
            List<String> errors = popErrors(session);
            String flash = popFlash(session);
            if (result.removedMissingProducts()) {
                flash = flash == null || flash.isBlank()
                        ? MISSING_PRODUCTS_MESSAGE
                        : flash + " " + MISSING_PRODUCTS_MESSAGE;
            }

            request.setAttribute("cartEmpty", result.products().isEmpty());
            request.setAttribute("items", result.products());
            request.setAttribute("totalFormatted", result.totalFormatted());
            request.setAttribute("errors", errors);
            request.setAttribute("flash", flash);
            request.setAttribute("form", popForm(session));

            response.setContentType("text/html; charset=UTF-8");
            request.getRequestDispatcher("/WEB-INF/cart/cart.jsp").forward(request, response);
        } catch (CartException e) {
            exceptionInWork(response, e);
        }
    }

    private void addToCart(HttpServletRequest request, HttpServletResponse response) throws IOException {
        CartRequestData cartRequestData = getCartAndProduct(request, response);
        try {
            cartService.addToCart(cartRequestData);
            request.setAttribute("flash", "Item added to cart.");
        } catch (CartException e) {
            exceptionInWork(response, e);
        }
    }

    private void updateCart(HttpServletRequest request, HttpServletResponse response) throws IOException {
        CartRequestData cartRequestData = getCartAndProduct(request, response);
        try {
            cartService.updateCart(cartRequestData);
            request.setAttribute("flash", "Item updated.");
        } catch (CartException e) {
            exceptionInWork(response, e);
        }
    }

    private void removeCart(HttpServletRequest request, HttpServletResponse response) throws IOException {
        CartRequestData cartRequestData = getCartAndProduct(request, response);
        try {
            cartService.removeCart(cartRequestData);
            request.setAttribute("flash", "Item removed from cart.");
        } catch (CartException e) {
            exceptionInWork(response, e);
        }
    }

    private List<String> popErrors(HttpSession session) {
        Object saved = session.getAttribute("errors");
        session.removeAttribute("errors");

        List<String> errors = new ArrayList<>();
        if (saved instanceof Collection<?> collection) {
            for (Object error : collection) {
                if (error != null) {
                    errors.add(error.toString());
                }
            }
        } else if (saved != null) {
            errors.add(saved.toString());
        }
        return errors;
    }

    private String popFlash(HttpSession session) {
        Object saved = session.getAttribute("flash");
        session.removeAttribute("flash");
        return saved == null ? null : saved.toString();
    }

    private Map<String, String> popForm(HttpSession session) {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("buyerName", "");
        form.put("email", "");

        Object saved = session.getAttribute("form");
        session.removeAttribute("form");
        if (saved instanceof Map<?, ?> savedForm) {
            for (String key : form.keySet()) {
                Object value = savedForm.get(key);
                if (value != null) {
                    form.put(key, value.toString());
                }
            }
        }
        return form;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            showCart(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        switch (pathInfo) {
            case "add" -> addToCart(request, response);
            case "update" -> updateCart(request, response);
            case "remove" -> removeCart(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

}

