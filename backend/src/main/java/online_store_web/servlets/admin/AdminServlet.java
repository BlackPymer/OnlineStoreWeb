package online_store_web.servlets.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import online_store_web.dto.catalog.CategoryDto;
import online_store_web.dto.catalog.ProductDto;
import online_store_web.dto.catalog.ProductList;
import online_store_web.exceptions.OnlineStoreWebException;
import online_store_web.exceptions.catalog.ProductNotFoundException;
import online_store_web.services.OrderService;
import online_store_web.services.catalog.CatalogService;
import online_store_web.servlets.WebUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/admin/*")
public class AdminServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(AdminServlet.class.getName());
    private static final String[] FORM_KEYS = {"name", "price", "categoryId", "description"};

    private final OrderService orderService;
    private final CatalogService catalogService;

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
        if (pathInfo == null || "/products".equals(pathInfo)) {
            showProducts(request, response);
        } else if ("/products/new".equals(pathInfo)) {
            showForm(request, response, null);
        } else if ("/products/edit".equals(pathInfo)) {
            Long id = parseLong(request.getParameter("id"));
            if (id == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
                return;
            }
            showForm(request, response, id);
        } else if ("/orders".equals(pathInfo)) {
            showOrders(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String pathInfo = request.getPathInfo();
        if ("/products/new".equals(pathInfo)) {
            saveProduct(request, response, null);
        } else if ("/products/edit".equals(pathInfo)) {
            Long id = parseLong(request.getParameter("id"));
            if (id == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
                return;
            }
            saveProduct(request, response, id);
        } else if ("/products/delete".equals(pathInfo)) {
            deleteProduct(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
        }
    }

    private void showProducts(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            ProductList productList = catalogService.getAllProducts();
            request.setAttribute("productList", productList);
            request.setAttribute("products", productList.products());
            request.setAttribute("flash", WebUtils.popFlash(request.getSession()));
            request.getRequestDispatcher("/WEB-INF/admin/products.jsp").forward(request, response);
        } catch (OnlineStoreWebException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Не удалось загрузить товары");
        }
    }

    private void showOrders(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("orderList", orderService.getAllOrders());
            request.setAttribute("flash", WebUtils.popFlash(request.getSession()));
            request.getRequestDispatcher("/WEB-INF/admin/orders.jsp").forward(request, response);
        } catch (OnlineStoreWebException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Не удалось загрузить заказы");
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, Long productId)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Map<String, String> form = new LinkedHashMap<>();
        for (String key : FORM_KEYS) {
            form.put(key, "");
        }

        if (productId != null) {
            try {
                ProductDto product = catalogService.getProduct(productId);
                form.put("name", product.name() == null ? "" : product.name());
                form.put("price", rawPrice(product.priceFormatted()));
                form.put("categoryId", String.valueOf(product.categoryId()));
                form.put("description", product.description() == null ? "" : product.description());
            } catch (ProductNotFoundException e) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
                return;
            } catch (OnlineStoreWebException e) {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Не удалось загрузить товар");
                return;
            }
        }

        Object saved = session.getAttribute("form");
        session.removeAttribute("form");
        if (saved instanceof Map<?, ?> savedForm) {
            for (String key : FORM_KEYS) {
                Object value = savedForm.get(key);
                if (value != null) {
                    form.put(key, value.toString());
                }
            }
        }

        try {
            List<CategoryDto> categories = catalogService.getCategories().categories();
            request.setAttribute("categories", categories);
            request.setAttribute("form", form);
            request.setAttribute("errors", WebUtils.popErrors(session));
            request.setAttribute("isEdit", productId != null);
            request.setAttribute("productId", productId);
            request.getRequestDispatcher("/WEB-INF/admin/product-form.jsp").forward(request, response);
        } catch (OnlineStoreWebException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Не удалось загрузить категории");
        }
    }

    private void saveProduct(HttpServletRequest request, HttpServletResponse response, Long productId)
            throws IOException {
        String rawName = value(request, "name");
        String rawPrice = value(request, "price");
        String rawCategoryId = value(request, "categoryId");
        String rawDescription = value(request, "description");

        Map<String, String> form = new LinkedHashMap<>();
        form.put("name", rawName);
        form.put("price", rawPrice);
        form.put("categoryId", rawCategoryId);
        form.put("description", rawDescription);

        List<String> errors = new ArrayList<>();
        String name = rawName.trim();
        String price = rawPrice.trim();
        String description = rawDescription.trim();

        if (name.isEmpty()) {
            errors.add("название не может быть пустым");
        } else if (name.length() > 100) {
            errors.add("название не должно превышать 100 символов");
        }

        Long categoryId = parseLong(rawCategoryId);
        String categoryName = null;
        CategoryDto selectedCategory = null;
        try {
            List<CategoryDto> categories = catalogService.getCategories().categories();
            if (rawCategoryId.trim().isEmpty()) {
                errors.add("категория не выбрана");
            } else if (categoryId == null) {
                errors.add("категория не выбрана");
            } else {
                for (CategoryDto category : categories) {
                    if (category.getId() == categoryId) {
                        selectedCategory = category;
                        categoryName = category.getName();
                        break;
                    }
                }
                if (selectedCategory == null) {
                    errors.add("категория не найдена");
                }
            }
        } catch (OnlineStoreWebException e) {
            errors.add("не удалось проверить категорию");
        }

        BigDecimal parsedPrice = null;
        if (price.isEmpty()) {
            errors.add("цена должна быть больше нуля");
        } else if (price.contains(",")) {
            errors.add("цена должна быть числом с точкой, без запятой");
        } else if (!price.matches("-?\\d+(\\.\\d+)?")) {
            errors.add("цена должна быть числом больше нуля");
        } else {
            try {
                parsedPrice = new BigDecimal(price);
                if (parsedPrice.compareTo(BigDecimal.ZERO) <= 0) {
                    errors.add("цена должна быть больше нуля");
                } else if (parsedPrice.compareTo(new BigDecimal("1000000")) > 0) {
                    errors.add("цена не должна превышать 1 000 000");
                } else if (price.contains(".") && price.substring(price.indexOf('.') + 1).length() > 2) {
                    errors.add("цена должна содержать не более 2 знаков после точки");
                }
            } catch (NumberFormatException e) {
                errors.add("цена должна быть числом больше нуля");
            }
        }

        if (description.length() > 1000) {
            errors.add("описание не должно превышать 1000 символов");
        }

        if (!name.isEmpty()) {
            try {
                for (ProductDto product : catalogService.getAllProducts().products()) {
                    if (productId != null && product.id() == productId) {
                        continue;
                    }
                    if (product.name() != null && product.name().equalsIgnoreCase(name)) {
                        errors.add("такое название уже занято");
                        break;
                    }
                }
            } catch (OnlineStoreWebException e) {
                errors.add("не удалось проверить уникальность названия");
            }
        }

        if (!errors.isEmpty()) {
            WebUtils.setErrors(request, errors);
            WebUtils.setForm(request, form);
            String back = productId == null
                    ? "/admin/products/new"
                    : "/admin/products/edit?id=" + productId;
            WebUtils.redirect303(request, response, back);
            return;
        }

        ProductDto productDto = new ProductDto(
                productId == null ? 0L : productId,
                name,
                description,
                parsedPrice.setScale(2).toPlainString() + " руб.",
                categoryId,
                categoryName
        );

        try {
            if (productId == null) {
                catalogService.addProduct(productDto);
                WebUtils.setFlash(request, "Товар «" + name + "» добавлен");
            } else {
                catalogService.updateProduct(productDto);
                WebUtils.setFlash(request, "Товар «" + name + "» сохранён");
            }
            WebUtils.redirect303(request, response, "/admin/products");
        } catch (ProductNotFoundException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
        } catch (OnlineStoreWebException e) {
            LOG.log(Level.SEVERE, "Не удалось сохранить товар", e);
            WebUtils.setErrors(request, List.of("не удалось сохранить товар"));
            WebUtils.setForm(request, form);
            String back = productId == null
                    ? "/admin/products/new"
                    : "/admin/products/edit?id=" + productId;
            WebUtils.redirect303(request, response, back);
        }
    }

    private void deleteProduct(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = parseLong(request.getParameter("id"));
        if (id == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
            return;
        }
        try {
            catalogService.deleteProduct(id);
            WebUtils.setFlash(request, "Товар удалён");
            WebUtils.redirect303(request, response, "/admin/products");
        } catch (ProductNotFoundException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
        } catch (OnlineStoreWebException e) {
            LOG.log(Level.SEVERE, "Не удалось удалить товар id=" + id, e);
            WebUtils.setErrors(request, List.of("не удалось удалить товар"));
            WebUtils.redirect303(request, response, "/admin/products");
        }
    }

    private String value(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value;
    }

    private Long parseLong(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String rawPrice(String priceFormatted) {
        if (priceFormatted == null) {
            return "";
        }
        return priceFormatted.replace("руб.", "").replace(" ", "").trim();
    }
}
