package online_store_web.servlets.catalog;

import jakarta.servlet.ServletException;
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

@WebServlet("/catalog/*")
public class CatalogServlet extends HttpServlet {
    private final CatalogService catalogService;

    public CatalogServlet() {
        this(new CatalogService());
    }

    public CatalogServlet(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null) {
            showCategories(req, resp);
            return;
        }
        if (pathInfo.matches("/\\d+")) {
            showCatalogPage(req, resp, pathInfo);
            return;
        }
        if (pathInfo.matches("/[^/]+")) {
            // нечисловой categoryId в пути — 400 по контракту
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "некорректный id");
            return;
        }
        resp.sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
    }

    private void showCategories(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            CategoryList lst = catalogService.getCategories();
            req.setAttribute("categories", lst.categories());
            req.getRequestDispatcher("/WEB-INF/catalog/categories.jsp").forward(req, resp);
        } catch (CatalogLoadingException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Не удалось загрузить каталог");
        }
    }

    private void showCatalogPage(HttpServletRequest req, HttpServletResponse resp, String path)
            throws IOException, ServletException {
        long id;
        try {
            id = Long.parseLong(path.substring(1));
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "некорректный id");
            return;
        }

        String productIdStr = req.getParameter("productId");
        try {
            if (productIdStr != null) {
                long productId;
                try {
                    productId = Long.parseLong(productIdStr);
                } catch (NumberFormatException e) {
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "некорректный id товара");
                    return;
                }
                ProductDto product = catalogService.getProduct(productId);
                req.setAttribute("product", product);
                req.getRequestDispatcher("/WEB-INF/catalog/product.jsp").forward(req, resp);
            } else {
                if (!catalogService.categoryExists(id)) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
                    return;
                }
                ProductList lst = catalogService.getCategoryProducts(id);
                req.setAttribute("categoryId", id);
                req.setAttribute("categoryName", catalogService.getCategoryName(id));
                req.setAttribute("products", lst.products());
                req.getRequestDispatcher("/WEB-INF/catalog/category.jsp").forward(req, resp);
            }
        } catch (ProductNotFoundException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
        } catch (CatalogLoadingException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Не удалось загрузить каталог");
        }
    }
}
