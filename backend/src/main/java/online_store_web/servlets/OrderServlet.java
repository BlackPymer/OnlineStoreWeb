package online_store_web.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import online_store_web.dto.orders.OrderDto;
import online_store_web.exceptions.order.OrderLoadingException;
import online_store_web.exceptions.order.OrderNotFoundException;
import online_store_web.services.OrderService;

import java.io.IOException;

@WebServlet("/orders/*")
public class OrderServlet extends HttpServlet {
    private final OrderService orderService;

    public OrderServlet() {
        this(new OrderService());
    }

    public OrderServlet(OrderService orderService) {
        this.orderService = orderService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || !pathInfo.matches("/\\d+")) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
            return;
        }

        long orderId;
        try {
            orderId = Long.parseLong(pathInfo.substring(1));
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
            return;
        }

        try {
            OrderDto order = orderService.getOrder(orderId);
            request.setAttribute("orderId", order.id());
            request.setAttribute("createdAtFormatted", order.createdAtFormatted());
            request.setAttribute("buyerName", order.buyerName());
            request.setAttribute("buyerEmail", order.buyerEmail());
            request.setAttribute("items", order.items());
            request.setAttribute("totalFormatted", order.totalFormatted());
            request.setAttribute("order", order);
            request.getRequestDispatcher("/WEB-INF/orders/order.jsp").forward(request, response);
        } catch (OrderNotFoundException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
        } catch (OrderLoadingException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Не удалось загрузить заказ");
        }
    }
}
