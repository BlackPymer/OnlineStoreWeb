package online_store_web.servlets.catalog;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import online_store_web.dto.catalog.CategoryDto;
import online_store_web.dto.catalog.CategoryList;
import online_store_web.dto.catalog.ProductDto;
import online_store_web.dto.catalog.ProductList;
import online_store_web.exceptions.catalog.CatalogLoadingException;
import online_store_web.exceptions.catalog.ProductNotFoundException;
import online_store_web.services.catalog.CatalogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.*;

class CatalogServletTest {
    private CatalogService catalogService;
    private CatalogServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private RequestDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        catalogService = mock(CatalogService.class);
        servlet = new CatalogServlet(catalogService);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);
    }

    @Test
    void categoriesPagePassesCategoriesAndForwards() throws Exception {
        CategoryList categories = new CategoryList(List.of(new CategoryDto(1L, "Периферия", 3L)));
        when(request.getPathInfo()).thenReturn(null);
        when(catalogService.getCategories()).thenReturn(categories);
        when(request.getRequestDispatcher("/WEB-INF/catalog/categories.jsp")).thenReturn(dispatcher);

        servlet.doGet(request, response);

        verify(request).setAttribute("categories", categories.categories());
        verify(dispatcher).forward(request, response);
    }

    @Test
    void categoriesLoadingErrorSends500() throws Exception {
        when(request.getPathInfo()).thenReturn(null);
        when(catalogService.getCategories()).thenThrow(new CatalogLoadingException("db down"));

        servlet.doGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Не удалось загрузить каталог");
    }

    @Test
    void categoryPagePassesProductsAndForwards() throws Exception {
        ProductList products = new ProductList(List.of(
                new ProductDto(1L, "Мышь", "Оптическая", "25.00 руб.", 2L, "Периферия")));
        when(request.getPathInfo()).thenReturn("/2");
        when(request.getParameter("productId")).thenReturn(null);
        when(catalogService.categoryExists(2L)).thenReturn(true);
        when(catalogService.getCategoryName(2L)).thenReturn("Периферия");
        when(catalogService.getCategoryProducts(2L)).thenReturn(products);
        when(request.getRequestDispatcher("/WEB-INF/catalog/category.jsp")).thenReturn(dispatcher);

        servlet.doGet(request, response);

        verify(request).setAttribute("categoryId", 2L);
        verify(request).setAttribute("categoryName", "Периферия");
        verify(request).setAttribute("products", products.products());
        verify(dispatcher).forward(request, response);
    }

    @Test
    void missingCategorySends404() throws Exception {
        when(request.getPathInfo()).thenReturn("/99");
        when(request.getParameter("productId")).thenReturn(null);
        when(catalogService.categoryExists(99L)).thenReturn(false);

        servlet.doGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
        verify(catalogService, never()).getCategoryProducts(99L);
    }

    @Test
    void productPagePassesProductAndForwards() throws Exception {
        ProductDto product = new ProductDto(1L, "Мышь", "Оптическая", "25.00 руб.", 2L, "Периферия");
        when(request.getPathInfo()).thenReturn("/2");
        when(request.getParameter("productId")).thenReturn("1");
        when(catalogService.getProduct(1L)).thenReturn(product);
        when(request.getRequestDispatcher("/WEB-INF/catalog/product.jsp")).thenReturn(dispatcher);

        servlet.doGet(request, response);

        verify(request).setAttribute("product", product);
        verify(dispatcher).forward(request, response);
    }

    @Test
    void missingProductSends404() throws Exception {
        when(request.getPathInfo()).thenReturn("/2");
        when(request.getParameter("productId")).thenReturn("99");
        when(catalogService.getProduct(99L)).thenThrow(new ProductNotFoundException("Product not found"));

        servlet.doGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
    }

    @Test
    void invalidProductIdSends400() throws Exception {
        when(request.getPathInfo()).thenReturn("/2");
        when(request.getParameter("productId")).thenReturn("abc");

        servlet.doGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_BAD_REQUEST, "некорректный id товара");
        verifyNoInteractions(catalogService);
    }

    @Test
    void catalogPageLoadingErrorSends500() throws Exception {
        when(request.getPathInfo()).thenReturn("/2");
        when(request.getParameter("productId")).thenReturn(null);
        when(catalogService.categoryExists(2L)).thenReturn(true);
        when(catalogService.getCategoryName(2L)).thenReturn("Периферия");
        when(catalogService.getCategoryProducts(2L)).thenThrow(new CatalogLoadingException("db down"));

        servlet.doGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Не удалось загрузить каталог");
    }

    @Test
    void nonNumericCategoryIdSends400() throws Exception {
        when(request.getPathInfo()).thenReturn("/abc");

        servlet.doGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_BAD_REQUEST, "некорректный id");
        verifyNoInteractions(catalogService);
    }

    @Test
    void negativeCategoryIdSends400() throws Exception {
        when(request.getPathInfo()).thenReturn("/-1");

        servlet.doGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_BAD_REQUEST, "некорректный id");
        verifyNoInteractions(catalogService);
    }

    @Test
    void unknownNestedCatalogPathSends404() throws Exception {
        when(request.getPathInfo()).thenReturn("/abc/extra");

        servlet.doGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_NOT_FOUND, "не найдено");
        verifyNoInteractions(catalogService);
    }
}
