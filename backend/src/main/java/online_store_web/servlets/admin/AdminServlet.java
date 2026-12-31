package online_store_web.servlets.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import online_store_web.dto.catalog.ProductDto;
import online_store_web.dto.catalog.ProductList;
import online_store_web.dto.orders.OrderListDto;
import online_store_web.exceptions.OnlineStoreWebException;
import online_store_web.exceptions.catalog.ProductNotFoundException;
import online_store_web.services.OrderService;
import online_store_web.services.catalog.CatalogService;

import java.io.IOException;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
    private final OrderService orderService;
    private final CatalogService catalogService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AdminServlet() {
        this(new OrderService(), new CatalogService());
    }

    public AdminServlet(OrderService orderService, CatalogService catalogService) {
        this.orderService = orderService;
        this.catalogService = catalogService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if ("/orders".equals(pathInfo)) {
            try {
                OrderListDto orderListDto = orderService.getAllOrders();
                request.setAttribute("orderList", orderListDto);
                request.getRequestDispatcher("/admin/orders.jsp").forward(request, response);
            } catch (OnlineStoreWebException e) {
                writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
            }
        } else if ("/products".equals(pathInfo)) {
            try {
                ProductList productList = catalogService.getAllProducts();
                request.setAttribute("productList", productList);
                request.getRequestDispatcher("/admin/products.jsp").forward(request, response);
            } catch (OnlineStoreWebException e) {
                writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
            }
        } else {
            response.setStatus(404);
            request.setCharacterEncoding("UTF-8");
            response.getWriter().write("404 Not Found");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String pathInfo = request.getPathInfo();
        if ("/update_product".equals(pathInfo)) {
            try {
                ProductDto productDto = objectMapper.readValue(request.getReader(), ProductDto.class);
                catalogService.updateProduct(productDto);
                response.setStatus(200);
            } catch (OnlineStoreWebException e) {
                writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
            }
        } else if ("/delete_product".equals(pathInfo)) {
            try {
                long id = Long.parseLong(request.getParameter("id"));
                catalogService.deleteProduct(id);
                response.setStatus(200);
            } catch (ProductNotFoundException e) {
                writeError(response, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
            } catch (OnlineStoreWebException e) {
                writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
            }
        } else if ("/add_product".equals(pathInfo)) {
            try {
                ProductDto productDto = objectMapper.readValue(request.getReader(), ProductDto.class);
                catalogService.addProduct(productDto);
                response.setStatus(200);
            } catch (OnlineStoreWebException e) {
                writeError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
            }
        }
    }

    private void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("text/html; charset=UTF-8");
        response.getWriter().write(message == null || message.isBlank() ? "Произошла ошибка" : message);
    }
}
