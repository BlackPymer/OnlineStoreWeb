package online_store_web.servlets.admin;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import online_store_web.dto.catalog.CategoryDto;
import online_store_web.dto.catalog.CategoryList;
import online_store_web.dto.catalog.ProductDto;
import online_store_web.dto.catalog.ProductList;
import online_store_web.dto.orders.OrderListDto;
import online_store_web.exceptions.ProductsLoadingException;
import online_store_web.exceptions.catalog.ProductNotFoundException;
import online_store_web.exceptions.order.OrderLoadingException;
import online_store_web.services.OrderService;
import online_store_web.services.catalog.CatalogService;
import online_store_web.testsupport.HttpMocks;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AdminServletTest {
    private OrderService orderService;
    private CatalogService catalogService;
    private AdminServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        orderService = mock(OrderService.class);
        catalogService = mock(CatalogService.class);
        servlet = new AdminServlet(orderService, catalogService);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = HttpMocks.mockSession();
        HttpMocks.attachSession(request, session);
        when(request.getContextPath()).thenReturn("");
        dispatcher = mock(RequestDispatcher.class);
    }

    private void stubCategories() {
        when(catalogService.getCategories()).thenReturn(new CategoryList(List.of(
                new CategoryDto(1L, "Периферия", 3L),
                new CategoryDto(2L, "Мониторы", 1L),
                new CategoryDto(3L, "Аудио", 0L)
        )));
    }

    private void stubProducts(ProductDto... products) {
        when(catalogService.getAllProducts()).thenReturn(new ProductList(List.of(products)));
    }

    @Test
    void getProductsPassesListsAndForwards() throws Exception {
        ProductDto mouse = new ProductDto(1L, "Мышь", "Оптическая", "25.00 руб.", 1L, "Периферия");
        stubProducts(mouse);
        session.setAttribute("flash", "Готово");
        when(request.getPathInfo()).thenReturn("/products");
        when(request.getRequestDispatcher("/WEB-INF/admin/products.jsp")).thenReturn(dispatcher);

        servlet.doGet(request, response);

        verify(request).setAttribute("productList", new ProductList(List.of(mouse)));
        verify(request).setAttribute("products", List.of(mouse));
        verify(request).setAttribute("flash", "Готово");
        verify(dispatcher).forward(request, response);
    }

    @Test
    void getProductsErrorSends500() throws Exception {
        when(request.getPathInfo()).thenReturn("/products");
        when(catalogService.getAllProducts()).thenThrow(new ProductsLoadingException("db down", new RuntimeException()));

        servlet.doGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Не удалось загрузить товары");
    }

    @Test
    void getOrdersPassesOrderListAndForwards() throws Exception {
        OrderListDto orders = new OrderListDto(List.of());
        when(request.getPathInfo()).thenReturn("/orders");
        when(orderService.getAllOrders()).thenReturn(orders);
        when(request.getRequestDispatcher("/WEB-INF/admin/orders.jsp")).thenReturn(dispatcher);

        servlet.doGet(request, response);

        verify(request).setAttribute("orderList", orders);
        verify(dispatcher).forward(request, response);
    }

    @Test
    void getOrdersErrorSends500() throws Exception {
        when(request.getPathInfo()).thenReturn("/orders");
        when(orderService.getAllOrders()).thenThrow(new OrderLoadingException("db down", new RuntimeException()));

        servlet.doGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Не удалось загрузить заказы");
    }

    @Test
    void getNewProductFormPassesCategoriesAndDefaults() throws Exception {
        stubCategories();
        when(request.getPathInfo()).thenReturn("/products/new");
        when(request.getRequestDispatcher("/WEB-INF/admin/product-form.jsp")).thenReturn(dispatcher);

        servlet.doGet(request, response);

        ArgumentCaptor<Object> categoriesCaptor = ArgumentCaptor.forClass(Object.class);
        verify(request).setAttribute(eq("categories"), categoriesCaptor.capture());
        @SuppressWarnings("unchecked")
        List<CategoryDto> categories = (List<CategoryDto>) categoriesCaptor.getValue();
        assertEquals(List.of("Периферия", "Мониторы", "Аудио"),
                categories.stream().map(CategoryDto::getName).toList());
        verify(request).setAttribute("isEdit", false);
        verify(request).setAttribute("errors", List.of());
        ArgumentCaptor<Object> formCaptor = ArgumentCaptor.forClass(Object.class);
        verify(request).setAttribute(eq("form"), formCaptor.capture());
        Map<?, ?> form = (Map<?, ?>) formCaptor.getValue();
        assertEquals("", form.get("name"));
        assertEquals("", form.get("price"));
        assertEquals("", form.get("categoryId"));
        assertEquals("", form.get("description"));
        verify(dispatcher).forward(request, response);
    }

    @Test
    void getEditProductFormPrefillsValues() throws Exception {
        stubCategories();
        ProductDto product = new ProductDto(1L, "Клавиатура", "Описание", "60.00 руб.", 1L, "Периферия");
        when(catalogService.getProduct(1L)).thenReturn(product);
        when(request.getPathInfo()).thenReturn("/products/edit");
        when(request.getParameter("id")).thenReturn("1");
        when(request.getRequestDispatcher("/WEB-INF/admin/product-form.jsp")).thenReturn(dispatcher);

        servlet.doGet(request, response);

        verify(request).setAttribute("isEdit", true);
        verify(request).setAttribute("productId", 1L);
        ArgumentCaptor<Object> formCaptor = ArgumentCaptor.forClass(Object.class);
        verify(request).setAttribute(eq("form"), formCaptor.capture());
        Map<?, ?> form = (Map<?, ?>) formCaptor.getValue();
        assertEquals("Клавиатура", form.get("name"));
        assertEquals("60.00", form.get("price"));
        assertEquals("1", form.get("categoryId"));
        assertEquals("Описание", form.get("description"));
    }

    @Test
    void getEditProductFormRestoresStoredFormAndErrors() throws Exception {
        stubCategories();
        when(catalogService.getProduct(1L)).thenReturn(
                new ProductDto(1L, "Клавиатура", "Описание", "60.00 руб.", 1L, "Периферия"));
        session.setAttribute("form", Map.of("name", "Новое имя", "price", "xx", "categoryId", "2", "description", "d"));
        session.setAttribute("errors", List.of("ошибка"));
        when(request.getPathInfo()).thenReturn("/products/edit");
        when(request.getParameter("id")).thenReturn("1");
        when(request.getRequestDispatcher("/WEB-INF/admin/product-form.jsp")).thenReturn(dispatcher);

        servlet.doGet(request, response);

        ArgumentCaptor<Object> formCaptor = ArgumentCaptor.forClass(Object.class);
        verify(request).setAttribute(eq("form"), formCaptor.capture());
        Map<?, ?> form = (Map<?, ?>) formCaptor.getValue();
        assertEquals("Новое имя", form.get("name"));
        assertEquals("xx", form.get("price"));
        assertEquals("2", form.get("categoryId"));
        verify(request).setAttribute("errors", List.of("ошибка"));
    }

    @Test
    void getEditProductFormWithInvalidIdSends404() throws Exception {
        when(request.getPathInfo()).thenReturn("/products/edit");
        when(request.getParameter("id")).thenReturn("abc");

        servlet.doGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
        verifyNoInteractions(catalogService);
    }

    @Test
    void getEditProductFormWithMissingProductSends404() throws Exception {
        when(request.getPathInfo()).thenReturn("/products/edit");
        when(request.getParameter("id")).thenReturn("99");
        when(catalogService.getProduct(99L)).thenThrow(new ProductNotFoundException("не найдено"));

        servlet.doGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
    }

    @Test
    void getUnknownPathSends404() throws Exception {
        when(request.getPathInfo()).thenReturn("/unknown");

        servlet.doGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
    }

    @Test
    void addProductWithInvalidFieldsStoresErrorsAndFormAndRedirects() throws Exception {
        stubCategories();
        stubProducts(new ProductDto(1L, "Мышь", "d", "25.00 руб.", 1L, "Периферия"));
        when(request.getPathInfo()).thenReturn("/products/new");
        when(request.getParameter("name")).thenReturn("");
        when(request.getParameter("price")).thenReturn("abc");
        when(request.getParameter("categoryId")).thenReturn("");
        when(request.getParameter("description")).thenReturn("d");

        servlet.doPost(request, response);

        verify(catalogService, never()).addProduct(any());
        @SuppressWarnings("unchecked")
        List<String> errors = (List<String>) session.getAttribute("errors");
        assertTrue(errors.contains("название не может быть пустым"));
        assertTrue(errors.contains("категория не выбрана"));
        assertTrue(errors.contains("цена должна быть числом больше нуля"));
        Map<?, ?> form = (Map<?, ?>) session.getAttribute("form");
        assertEquals("abc", form.get("price"));
        assertEquals("d", form.get("description"));
        verify(response).setStatus(HttpServletResponse.SC_SEE_OTHER);
        verify(response).setHeader("Location", "/admin/products/new");
    }

    @Test
    void addProductRejectsDuplicateNameAndBadPrices() throws Exception {
        stubCategories();
        stubProducts(new ProductDto(1L, "Мышь", "d", "25.00 руб.", 1L, "Периферия"));
        when(request.getPathInfo()).thenReturn("/products/new");
        when(request.getParameter("name")).thenReturn("Мышь");
        when(request.getParameter("price")).thenReturn("10,50");
        when(request.getParameter("categoryId")).thenReturn("1");
        when(request.getParameter("description")).thenReturn("d");

        servlet.doPost(request, response);

        verify(catalogService, never()).addProduct(any());
        @SuppressWarnings("unchecked")
        List<String> errors = (List<String>) session.getAttribute("errors");
        assertTrue(errors.contains("такое название уже занято"));
        assertTrue(errors.contains("цена должна быть числом с точкой, без запятой"));
    }

    @Test
    void addProductRejectsZeroNegativeTooLargeAndTooPrecisePrices() throws Exception {
        stubCategories();
        stubProducts(new ProductDto(1L, "Мышь", "d", "25.00 руб.", 1L, "Периферия"));

        for (String price : List.of("0", "-5", "1000000.01", "1.234")) {
            session.removeAttribute("errors");
            when(request.getPathInfo()).thenReturn("/products/new");
            when(request.getParameter("name")).thenReturn("Новый " + price);
            when(request.getParameter("price")).thenReturn(price);
            when(request.getParameter("categoryId")).thenReturn("1");
            when(request.getParameter("description")).thenReturn("d");

            servlet.doPost(request, response);

            @SuppressWarnings("unchecked")
            List<String> errors = (List<String>) session.getAttribute("errors");
            assertNotNull(errors, "price=" + price);
            assertFalse(errors.isEmpty(), "price=" + price);
        }
        verify(catalogService, never()).addProduct(any());
    }

    @Test
    void addProductValidCallsServiceAndRedirects() throws Exception {
        stubCategories();
        stubProducts(new ProductDto(1L, "Мышь", "d", "25.00 руб.", 1L, "Периферия"));
        when(request.getPathInfo()).thenReturn("/products/new");
        when(request.getParameter("name")).thenReturn("Наушники");
        when(request.getParameter("price")).thenReturn("150.00");
        when(request.getParameter("categoryId")).thenReturn("3");
        when(request.getParameter("description")).thenReturn("Беспроводные");

        servlet.doPost(request, response);

        verify(catalogService).addProduct(new ProductDto(0L, "Наушники", "Беспроводные",
                "150.00 руб.", 3L, "Аудио"));
        verify(session).setAttribute("flash", "Товар «Наушники» добавлен");
        verify(response).setStatus(HttpServletResponse.SC_SEE_OTHER);
        verify(response).setHeader("Location", "/admin/products");
    }

    @Test
    void updateProductValidCallsServiceAndRedirects() throws Exception {
        stubCategories();
        stubProducts(new ProductDto(1L, "Клавиатура", "d", "60.00 руб.", 1L, "Периферия"));
        when(request.getPathInfo()).thenReturn("/products/edit");
        when(request.getParameter("id")).thenReturn("1");
        when(request.getParameter("name")).thenReturn("Клавиатура");
        when(request.getParameter("price")).thenReturn("70.00");
        when(request.getParameter("categoryId")).thenReturn("1");
        when(request.getParameter("description")).thenReturn("Описание");

        servlet.doPost(request, response);

        verify(catalogService).updateProduct(new ProductDto(1L, "Клавиатура", "Описание",
                "70.00 руб.", 1L, "Периферия"));
        verify(session).setAttribute("flash", "Товар «Клавиатура» сохранён");
        verify(response).setHeader("Location", "/admin/products");
    }

    @Test
    void updateProductServiceErrorStoresErrorAndRedirectsToEdit() throws Exception {
        stubCategories();
        stubProducts();
        when(request.getPathInfo()).thenReturn("/products/edit");
        when(request.getParameter("id")).thenReturn("1");
        when(request.getParameter("name")).thenReturn("Клавиатура");
        when(request.getParameter("price")).thenReturn("70.00");
        when(request.getParameter("categoryId")).thenReturn("1");
        when(request.getParameter("description")).thenReturn("Описание");
        doThrow(new ProductsLoadingException("db down", new RuntimeException()))
                .when(catalogService).updateProduct(any());

        servlet.doPost(request, response);

        verify(session).setAttribute("errors", List.of("не удалось сохранить товар"));
        verify(response).setHeader("Location", "/admin/products/edit?id=1");
    }

    @Test
    void deleteProductCallsServiceAndRedirects() throws Exception {
        when(request.getPathInfo()).thenReturn("/products/delete");
        when(request.getParameter("id")).thenReturn("7");

        servlet.doPost(request, response);

        verify(catalogService).deleteProduct(7L);
        verify(session).setAttribute("flash", "Товар удалён");
        verify(response).setStatus(HttpServletResponse.SC_SEE_OTHER);
        verify(response).setHeader("Location", "/admin/products");
    }

    @Test
    void deleteMissingProductSends404() throws Exception {
        when(request.getPathInfo()).thenReturn("/products/delete");
        when(request.getParameter("id")).thenReturn("99");
        doThrow(new ProductNotFoundException("не найдено")).when(catalogService).deleteProduct(99L);

        servlet.doPost(request, response);

        verify(response).sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
    }

    @Test
    void deleteProductServiceErrorStoresMessageAndRedirects() throws Exception {
        when(request.getPathInfo()).thenReturn("/products/delete");
        when(request.getParameter("id")).thenReturn("7");
        doThrow(new ProductsLoadingException("db down", new RuntimeException()))
                .when(catalogService).deleteProduct(7L);

        servlet.doPost(request, response);

        verify(session).setAttribute("errors", List.of("не удалось удалить товар"));
        verify(response).setHeader("Location", "/admin/products");
    }

    @Test
    void postUnknownPathSends404() throws Exception {
        when(request.getPathInfo()).thenReturn("/unknown");

        servlet.doPost(request, response);

        verify(response).sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
    }
}
