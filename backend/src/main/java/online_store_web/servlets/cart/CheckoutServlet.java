package online_store_web.servlets.cart;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import online_store_web.exceptions.order.OrderCreatingException;
import online_store_web.services.OrderService;
import online_store_web.services.cart.Cart;

import java.io.IOException;

@WebServlet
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
        String token = request.getParameter("token");
        if (token == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.setContentType("text/plain");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write("Token is required");
            return;
        }

        Cart cart = (Cart) request.getSession().getAttribute("cart");
        if (cart == null) {
            response.setStatus(HttpServletResponse.SC_LENGTH_REQUIRED);
            response.setContentType("text/plain");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write("Cart is empty");
            return;
        }
        try {
            orderService.createOrdersFromCart(cart, token);
        }
        catch (OrderCreatingException e){
            response.setStatus(400);
            response.setContentType("text/plain");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(e.getMessage());
            return;
        }
        response.sendRedirect("order_success.jsp");
    }
}
