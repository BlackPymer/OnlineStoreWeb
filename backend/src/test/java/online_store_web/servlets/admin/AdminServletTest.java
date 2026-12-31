package online_store_web.servlets.admin;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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

import java.io.BufferedReader;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class AdminServletTest {
    private static final String PRODUCT_JSON = """
            {"id":1,"name":"Мышь","description":"Оптическая","priceFormatted":"25.00 руб.","categoryId":2,"categoryName":"Периферия"}
            """;

    private OrderService orderService;
    private CatalogService catalogService;
    private AdminServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private RequestDispatcher dispatcher;
    private StringWriter body;

    @BeforeEach
    void setUp() throws Exception {
        orderService = mock(OrderService.class);
        catalogService = mock(CatalogService.class);
        servlet = new AdminServlet(orderService, catalogService);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);
        body = HttpMocks.attachWriter(response);
    }

    @Test
    void getOrdersPassesOrderListAndForwards() throws Exception {
        OrderListDto orders = new OrderListDto(List.of());
        when(request.getPathInfo()).thenReturn("/orders");
        when(orderService.getAllOrders()).thenReturn(orders);
        when(request.getRequestDispatcher("/admin/orders.jsp")).thenReturn(dispatcher);

        servlet.doGet(request, response);

        verify(request).setAttribute("orderList", orders);
        verify(dispatcher).forward(request, response);
    }

    @Test
    void getOrdersErrorWrites500() throws Exception {
        when(request.getPathInfo()).thenReturn("/orders");
        when(orderService.getAllOrders()).thenThrow(new OrderLoadingException("Не удалось загрузить заказы", new RuntimeException()));

        servlet.doGet(request, response);

        verify(response).setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        verify(response).setContentType("text/html; charset=UTF-8");
        assertEquals("Не удалось загрузить заказы", body.toString());
    }

    @Test
    void getProductsPassesProductListAndForwards() throws Exception {
        ProductList products = new ProductList(List.of(
                new ProductDto(1L, "Мышь", "Оптическая", "25.00 руб.", 2L, "Периферия")));
        when(request.getPathInfo()).thenReturn("/products");
        when(catalogService.getAllProducts()).thenReturn(products);
        when(request.getRequestDispatcher("/admin/products.jsp")).thenReturn(dispatcher);

        servlet.doGet(request, response);

        verify(request).setAttribute("productList", products);
        verify(dispatcher).forward(request, response);
    }

    @Test
    void getProductsErrorWrites500() throws Exception {
        when(request.getPathInfo()).thenReturn("/products");
        when(catalogService.getAllProducts()).thenThrow(new ProductsLoadingException("db down", new RuntimeException()));

        servlet.doGet(request, response);

        verify(response).setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        assertEquals("db down", body.toString());
    }

    @Test
    void getUnknownPathWrites404() throws Exception {
        when(request.getPathInfo()).thenReturn("/unknown");

        servlet.doGet(request, response);

        verify(response).setStatus(HttpServletResponse.SC_NOT_FOUND);
        verify(request).setCharacterEncoding("UTF-8");
        assertEquals("404 Not Found", body.toString());
    }

    @Test
    void updateProductParsesJsonAndReturns200() throws Exception {
        when(request.getPathInfo()).thenReturn("/update_product");
        when(request.getReader()).thenReturn(new BufferedReader(new StringReader(PRODUCT_JSON)));

        servlet.doPost(request, response);

        verify(catalogService).updateProduct(new ProductDto(1L, "Мышь", "Оптическая", "25.00 руб.", 2L, "Периферия"));
        verify(response).setStatus(200);
    }

    @Test
    void updateProductErrorWrites500() throws Exception {
        when(request.getPathInfo()).thenReturn("/update_product");
        when(request.getReader()).thenReturn(new BufferedReader(new StringReader(PRODUCT_JSON)));
        doThrow(new ProductsLoadingException("db down", new RuntimeException()))
                .when(catalogService).updateProduct(any());

        servlet.doPost(request, response);

        verify(response).setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        assertEquals("db down", body.toString());
    }

    @Test
    void deleteProductCallsServiceAndReturns200() throws Exception {
        when(request.getPathInfo()).thenReturn("/delete_product");
        when(request.getParameter("id")).thenReturn("7");

        servlet.doPost(request, response);

        verify(catalogService).deleteProduct(7L);
        verify(response).setStatus(200);
    }

    @Test
    void deleteMissingProductReturns404() throws Exception {
        when(request.getPathInfo()).thenReturn("/delete_product");
        when(request.getParameter("id")).thenReturn("99");
        doThrow(new ProductNotFoundException("Product not found")).when(catalogService).deleteProduct(99L);

        servlet.doPost(request, response);

        verify(response).setStatus(HttpServletResponse.SC_NOT_FOUND);
        assertEquals("Product not found", body.toString());
    }

    @Test
    void deleteProductErrorWrites500() throws Exception {
        when(request.getPathInfo()).thenReturn("/delete_product");
        when(request.getParameter("id")).thenReturn("7");
        doThrow(new ProductsLoadingException("db down", new RuntimeException())).when(catalogService).deleteProduct(7L);

        servlet.doPost(request, response);

        verify(response).setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        assertEquals("db down", body.toString());
    }

    @Test
    void addProductParsesJsonAndReturns200() throws Exception {
        when(request.getPathInfo()).thenReturn("/add_product");
        when(request.getReader()).thenReturn(new BufferedReader(new StringReader(PRODUCT_JSON)));

        servlet.doPost(request, response);

        verify(catalogService).addProduct(new ProductDto(1L, "Мышь", "Оптическая", "25.00 руб.", 2L, "Периферия"));
        verify(response).setStatus(200);
    }

    @Test
    void addProductErrorWrites500() throws Exception {
        when(request.getPathInfo()).thenReturn("/add_product");
        when(request.getReader()).thenReturn(new BufferedReader(new StringReader(PRODUCT_JSON)));
        doThrow(new ProductsLoadingException("db down", new RuntimeException()))
                .when(catalogService).addProduct(any());

        servlet.doPost(request, response);

        verify(response).setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        assertEquals("db down", body.toString());
    }
}
