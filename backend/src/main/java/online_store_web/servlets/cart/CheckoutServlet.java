package online_store_web.servlets.cart;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import online_store_web.services.OrderService;

import java.io.IOException;

@WebServlet
public class CheckoutServlet extends HttpServlet {
    private final OrderService orderService = new OrderService();
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String token = request.getParameter("token");
        if(token == null){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }
    }
}
