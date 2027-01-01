package online_store_web.services.catalog;

import online_store_web.db.dao.CategoryDao;
import online_store_web.db.dao.ProductDao;
import online_store_web.db.entities.CategoryEntity;
import online_store_web.db.entities.ProductEntity;
import online_store_web.dto.catalog.CategoryDto;
import online_store_web.dto.catalog.CategoryList;
import online_store_web.dto.catalog.ProductDto;
import online_store_web.dto.catalog.ProductList;
import online_store_web.exceptions.ProductsLoadingException;
import online_store_web.exceptions.catalog.CatalogLoadingException;
import online_store_web.exceptions.catalog.ProductNotFoundException;
import online_store_web.exceptions.db.DataAccessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CatalogServiceTest {
    private ProductDao productDao;
    private CategoryDao categoryDao;
    private CatalogService catalogService;

    @BeforeEach
    void setUp() {
        productDao = mock(ProductDao.class);
        categoryDao = mock(CategoryDao.class);
        catalogService = new CatalogService(productDao, categoryDao);
    }

    private CategoryEntity category(long id, String name) {
        CategoryEntity category = mock(CategoryEntity.class);
        when(category.getId()).thenReturn(id);
        when(category.getName()).thenReturn(name);
        return category;
    }

    private ProductEntity product(long id, String name, String price, CategoryEntity category) {
        ProductEntity product = new ProductEntity(name, new BigDecimal(price), "description", category);
        product.setId(id);
        return product;
    }

    @Test
    void getCategoriesSortsByNameAndCountsProducts() {
        CategoryEntity peripherals = category(1L, "Периферия");
        CategoryEntity monitors = category(2L, "Мониторы");
        CategoryEntity audio = category(3L, "Аудио");
        when(categoryDao.getAllCategories()).thenReturn(new ArrayList<>(List.of(peripherals, monitors, audio)));
        when(productDao.countProductsByCategoryId(1L)).thenReturn(3L);
        when(productDao.countProductsByCategoryId(2L)).thenReturn(1L);
        when(productDao.countProductsByCategoryId(3L)).thenReturn(0L);

        CategoryList result = catalogService.getCategories();

        List<CategoryDto> categories = result.categories();
        assertEquals(3, categories.size());
        assertEquals("Аудио", categories.get(0).getName());
        assertEquals(0, categories.get(0).getProductsCount());
        assertEquals("Мониторы", categories.get(1).getName());
        assertEquals(1, categories.get(1).getProductsCount());
        assertEquals("Периферия", categories.get(2).getName());
        assertEquals(3, categories.get(2).getProductsCount());
    }

    @Test
    void getCategoriesWrapsDataAccessException() {
        when(categoryDao.getAllCategories()).thenThrow(new DataAccessException("db down", new RuntimeException()));

        CatalogLoadingException ex = assertThrows(CatalogLoadingException.class, () -> catalogService.getCategories());

        assertEquals("db down", ex.getMessage());
    }

    @Test
    void getCategoryProductsSortsAndMapsProducts() {
        CategoryEntity category = category(1L, "Периферия");
        ProductEntity mouse = product(2L, "Мышь", "25.00", category);
        ProductEntity keyboard = product(1L, "Клавиатура", "60.00", category);
        when(productDao.getAllProductsByCategoryId(1L)).thenReturn(new ArrayList<>(List.of(mouse, keyboard)));

        ProductList result = catalogService.getCategoryProducts(1L);

        assertEquals(2, result.products().size());
        ProductDto first = result.products().get(0);
        assertEquals("Клавиатура", first.name());
        assertEquals("60.00 руб.", first.priceFormatted());
        assertEquals(1L, first.categoryId());
        assertEquals("Периферия", first.categoryName());
        assertEquals("Мышь", result.products().get(1).name());
    }

    @Test
    void getCategoryProductsWrapsDataAccessException() {
        when(productDao.getAllProductsByCategoryId(1L))
                .thenThrow(new DataAccessException("db down", new RuntimeException()));

        assertThrows(CatalogLoadingException.class, () -> catalogService.getCategoryProducts(1L));
    }

    @Test
    void getAllProductsMapsEntities() {
        CategoryEntity category = category(1L, "Периферия");
        when(productDao.getAllProducts()).thenReturn(List.of(product(1L, "Мышь", "25.00", category)));

        ProductList result = catalogService.getAllProducts();

        assertEquals(1, result.products().size());
        assertEquals("Мышь", result.products().get(0).name());
    }

    @Test
    void getAllProductsWrapsDataAccessException() {
        when(productDao.getAllProducts()).thenThrow(new DataAccessException("db down", new RuntimeException()));

        assertThrows(ProductsLoadingException.class, () -> catalogService.getAllProducts());
    }

    @Test
    void getProductReturnsDto() {
        CategoryEntity category = category(1L, "Периферия");
        when(productDao.getProduct(2L)).thenReturn(product(2L, "Мышь", "25.00", category));

        ProductDto result = catalogService.getProduct(2L);

        assertEquals(2L, result.id());
        assertEquals("Мышь", result.name());
        assertEquals("25.00 руб.", result.priceFormatted());
        assertEquals(1L, result.categoryId());
        assertEquals("Периферия", result.categoryName());
    }

    @Test
    void getProductThrowsNotFound() {
        when(productDao.getProduct(99L)).thenReturn(null);

        ProductNotFoundException ex = assertThrows(ProductNotFoundException.class,
                () -> catalogService.getProduct(99L));

        assertEquals("Product not found", ex.getMessage());
    }

    @Test
    void getProductWrapsDataAccessException() {
        when(productDao.getProduct(1L)).thenThrow(new DataAccessException("db down", new RuntimeException()));

        assertThrows(CatalogLoadingException.class, () -> catalogService.getProduct(1L));
    }

    @Test
    void updateProductUpdatesEntityAndParsesPrice() {
        CategoryEntity category = category(1L, "Периферия");
        ProductEntity entity = product(1L, "Клавиатура", "60.00", category);
        when(productDao.getProduct(1L)).thenReturn(entity);
        when(categoryDao.getCategoryById(1L)).thenReturn(category);
        ProductDto dto = new ProductDto(1L, "Клавиатура Pro", "new description", "70.50 руб.", 1L, "Периферия");

        catalogService.updateProduct(dto);

        assertEquals("Клавиатура Pro", entity.getName());
        assertEquals("new description", entity.getDescription());
        assertEquals(0, new BigDecimal("70.50").compareTo(entity.getPrice()));
        assertSame(category, entity.getCategory());
        verify(productDao).updateProduct(entity);
    }

    @Test
    void updateProductThrowsWhenProductOrCategoryMissing() {
        when(productDao.getProduct(99L)).thenReturn(null);
        ProductDto dto = new ProductDto(99L, "Нет", "desc", "10.00 руб.", 1L, "Периферия");
        assertThrows(ProductNotFoundException.class, () -> catalogService.updateProduct(dto));

        ProductEntity entity = product(1L, "Мышь", "25.00", category(1L, "Периферия"));
        when(productDao.getProduct(1L)).thenReturn(entity);
        when(categoryDao.getCategoryById(1L)).thenReturn(null);
        ProductDto dtoWithMissingCategory = new ProductDto(1L, "Мышь", "desc", "25.00 руб.", 1L, "Периферия");
        assertThrows(ProductNotFoundException.class, () -> catalogService.updateProduct(dtoWithMissingCategory));
    }

    @Test
    void updateProductWrapsDataAccessException() {
        when(productDao.getProduct(1L)).thenThrow(new DataAccessException("db down", new RuntimeException()));
        ProductDto dto = new ProductDto(1L, "Клавиатура", "desc", "60.00 руб.", 1L, "Периферия");

        assertThrows(ProductsLoadingException.class, () -> catalogService.updateProduct(dto));
    }

    @Test
    void addProductCreatesEntityAndReturnsId() {
        CategoryEntity category = category(1L, "Аудио");
        when(categoryDao.getCategoryById(1L)).thenReturn(category);
        doAnswer(invocation -> {
            ProductEntity saved = invocation.getArgument(0);
            saved.setId(42L);
            return null;
        }).when(productDao).addProduct(any(ProductEntity.class));
        ProductDto dto = new ProductDto(0L, "Наушники", "Беспроводные", "150.00 руб.", 1L, "Аудио");

        long id = catalogService.addProduct(dto);

        assertEquals(42L, id);
        ArgumentCaptor<ProductEntity> captor = ArgumentCaptor.forClass(ProductEntity.class);
        verify(productDao).addProduct(captor.capture());
        ProductEntity saved = captor.getValue();
        assertEquals("Наушники", saved.getName());
        assertEquals("Беспроводные", saved.getDescription());
        assertEquals(0, new BigDecimal("150.00").compareTo(saved.getPrice()));
        assertSame(category, saved.getCategory());
    }

    @Test
    void addProductWrapsDataAccessException() {
        when(categoryDao.getCategoryById(1L)).thenThrow(new DataAccessException("db down", new RuntimeException()));
        ProductDto dto = new ProductDto(0L, "Наушники", "desc", "150.00 руб.", 1L, "Аудио");

        assertThrows(ProductsLoadingException.class, () -> catalogService.addProduct(dto));
    }

    @Test
    void deleteProductDeletesExistingEntity() {
        CategoryEntity category = category(1L, "Периферия");
        ProductEntity entity = product(1L, "Мышь", "25.00", category);
        when(productDao.getProduct(1L)).thenReturn(entity);

        catalogService.deleteProduct(1L);

        verify(productDao).deleteProduct(entity);
    }

    @Test
    void deleteProductThrowsNotFound() {
        when(productDao.getProduct(99L)).thenReturn(null);

        assertThrows(ProductNotFoundException.class, () -> catalogService.deleteProduct(99L));
        verify(productDao, never()).deleteProduct(any());
    }

    @Test
    void deleteProductWrapsDataAccessException() {
        when(productDao.getProduct(1L)).thenThrow(new DataAccessException("db down", new RuntimeException()));

        assertThrows(ProductsLoadingException.class, () -> catalogService.deleteProduct(1L));
    }

    @Test
    void categoryExistsAndGetCategoryNameUseCategoryDao() {
        CategoryEntity category = category(2L, "Мониторы");
        when(categoryDao.getCategoryById(2L)).thenReturn(category);
        when(categoryDao.getCategoryById(99L)).thenReturn(null);

        assertTrue(catalogService.categoryExists(2L));
        assertFalse(catalogService.categoryExists(99L));
        assertEquals("Мониторы", catalogService.getCategoryName(2L));
        assertThrows(ProductNotFoundException.class, () -> catalogService.getCategoryName(99L));
    }
}
