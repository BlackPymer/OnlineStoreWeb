package online_store_web.servlets.cart;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import online_store_web.exceptions.order.OrderCreatingException;
import online_store_web.services.OrderService;
import online_store_web.services.cart.Cart;
import online_store_web.servlets.WebUtils;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {
    private final OrderService orderService;

    public CheckoutServlet() {
        this(new OrderService());
    }

    public CheckoutServlet(OrderService orderService) {
        this.orderService = orderService;
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String buyerName = request.getParameter("buyerName");
        String email = request.getParameter("email");
        Cart cart = (Cart) request.getSession().getAttribute("cart");

        Map<String, String> form = new LinkedHashMap<>();
        form.put("buyerName", buyerName == null ? "" : buyerName);
        form.put("email", email == null ? "" : email);

        try {
            long orderId = orderService.createOrder(cart, buyerName, email);
            request.getSession().removeAttribute("cart");
            WebUtils.redirect303(request, response, "/orders/" + orderId);
        } catch (OrderCreatingException e) {
            WebUtils.setErrors(request, List.of(e.getMessage()));
            WebUtils.setForm(request, form);
            WebUtils.redirect303(request, response, "/cart");
        }
    }
}
