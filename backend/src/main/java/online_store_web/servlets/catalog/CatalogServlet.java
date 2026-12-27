package online_store_web.servlets.catalog;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import online_store_web.dto.catalog.CategoryList;
import online_store_web.dto.catalog.ProductDto;
import online_store_web.dto.catalog.ProductList;
import online_store_web.exceptions.catalog.CatalogLoadingException;
import online_store_web.exceptions.catalog.ProductNotFoundException;
import online_store_web.services.catalog.CatalogService;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/catalog/*")
public class CatalogServlet extends HttpServlet {
    private final CatalogService catalogService = new CatalogService();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        switch (pathInfo) {
            case null -> handleCategories(resp);
            case String s when s.matches("/\\d+") -> handleCatalogPage(req, resp, s);
            default -> writeText(resp, 404, "Resource not found: " + pathInfo);
        }
    }

    private void handleCategories(HttpServletResponse resp) throws IOException {
        try {
            CategoryList lst = catalogService.getCategories();
            writeJson(resp, lst);
        } catch (CatalogLoadingException e) {
            writeText(resp, 500, "Error in catalog loading: " + e.getMessage());
        }
    }

    private void handleCatalogPage(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        long id;
        try {
            id = Long.parseLong(path.substring(1));
        } catch (NumberFormatException e) {
            writeText(resp, 400, "Invalid id: " + path.substring(1));
            return;
        }

        String productIdStr = req.getParameter("productId");
        try {
            if (productIdStr != null) {
                long productId;
                try {
                    productId = Long.parseLong(productIdStr);
                } catch (NumberFormatException e) {
                    writeText(resp, 400, "Invalid productId: " + productIdStr);
                    return;
                }
                ProductDto product = catalogService.getProduct(productId);
                writeJson(resp, product);
            } else {
                ProductList lst = catalogService.getCategoryProducts(id);
                writeJson(resp, lst);
            }
        } catch (ProductNotFoundException e) {
            writeText(resp, 404, "Product not found");
        } catch (CatalogLoadingException e) {
            writeText(resp, 500, "Error in catalog page: " + e.getMessage());
        }
    }

    private void writeJson(HttpServletResponse resp, Object body) throws IOException {
        resp.setStatus(200);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(resp.getWriter(), body);
    }

    private void writeText(HttpServletResponse resp, int status, String text) throws IOException {
        resp.setStatus(status);
        resp.setContentType("text/plain; charset=UTF-8");
        PrintWriter out = resp.getWriter();
        out.write(text);
    }
}
