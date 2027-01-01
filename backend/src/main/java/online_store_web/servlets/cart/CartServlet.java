package online_store_web.servlets.cart;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import online_store_web.dto.cart.CartProductList;
import online_store_web.dto.cart.CartRequestData;
import online_store_web.exceptions.cart.CartException;
import online_store_web.services.cart.Cart;
import online_store_web.services.cart.CartService;
import online_store_web.servlets.WebUtils;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/cart/*")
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

    private Cart getOrCreateCart(HttpSession session) {
        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null) {
            cart = new Cart();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    private void showCart(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        HttpSession session = request.getSession();
        Cart cart = getOrCreateCart(session);

        try {
            CartProductList result = cartService.showCart(cart);
            List<String> errors = WebUtils.popErrors(session);
            String flash = WebUtils.popFlash(session);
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
            request.setAttribute("form", WebUtils.popForm(session, "buyerName", "email"));

            response.setContentType("text/html; charset=UTF-8");
            request.getRequestDispatcher("/WEB-INF/cart/cart.jsp").forward(request, response);
        } catch (CartException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Не удалось загрузить корзину");
        }
    }

    private Long parseLong(String value) {
        try {
            return value == null ? null : Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseInt(String value) {
        try {
            return value == null ? null : Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void addToCart(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();
        Cart cart = getOrCreateCart(session);
        Long productId = parseLong(request.getParameter("productId"));
        Integer quantity = parseInt(request.getParameter("quantity"));

        if (productId == null) {
            WebUtils.setErrors(request, List.of("не найдено"));
            WebUtils.redirect303(request, response, "/cart");
            return;
        }
        if (quantity == null) {
            WebUtils.setErrors(request, List.of("количество товара должно быть от 1 до 100"));
            WebUtils.redirect303(request, response, "/cart");
            return;
        }

        try {
            cartService.addToCart(new CartRequestData(cart, productId, quantity));
            WebUtils.setFlash(request, "Товар добавлен в корзину");
        } catch (CartException e) {
            WebUtils.setErrors(request, List.of(e.getMessage()));
        }
        WebUtils.redirect303(request, response, "/cart");
    }

    private void updateCart(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();
        Cart cart = getOrCreateCart(session);
        Long productId = parseLong(request.getParameter("productId"));
        Integer quantity = parseInt(request.getParameter("quantity"));

        if (productId == null) {
            WebUtils.setErrors(request, List.of("не найдено"));
            WebUtils.redirect303(request, response, "/cart");
            return;
        }
        if (quantity == null) {
            WebUtils.setErrors(request, List.of("количество товара должно быть от 1 до 100"));
            WebUtils.redirect303(request, response, "/cart");
            return;
        }

        try {
            boolean removedMissingProducts = cartService.updateCart(new CartRequestData(cart, productId, quantity));
            WebUtils.setFlash(request, removedMissingProducts ? MISSING_PRODUCTS_MESSAGE : "Количество обновлено");
        } catch (CartException e) {
            WebUtils.setErrors(request, List.of(e.getMessage()));
        }
        WebUtils.redirect303(request, response, "/cart");
    }

    private void removeCart(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();
        Cart cart = getOrCreateCart(session);
        Long productId = parseLong(request.getParameter("productId"));

        if (productId == null) {
            WebUtils.setErrors(request, List.of("не найдено"));
            WebUtils.redirect303(request, response, "/cart");
            return;
        }

        try {
            boolean removed = cartService.removeCart(new CartRequestData(cart, productId, null));
            if (removed) {
                WebUtils.setFlash(request, "Товар убран из корзины");
            }
        } catch (CartException e) {
            WebUtils.setErrors(request, List.of(e.getMessage()));
        }
        WebUtils.redirect303(request, response, "/cart");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            showCart(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
            return;
        }
        switch (pathInfo) {
            case "/add" -> addToCart(request, response);
            case "/update" -> updateCart(request, response);
            case "/remove" -> removeCart(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
        }
    }
}
