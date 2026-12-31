package online_store_web.integration;

import online_store_web.db.entities.CategoryEntity;
import online_store_web.db.entities.ProductEntity;
import online_store_web.db.hibernate.dao.HibernateProductDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HibernateProductDaoIntegrationTest {
    private final HibernateProductDao productDao = new HibernateProductDao();

    @BeforeEach
    void setUp() {
        TestDb.clear();
    }

    @Test
    void getAllProductsByCategoryIdReturnsOnlyThatCategory() {
        CategoryEntity peripherals = TestDb.category("Периферия");
        CategoryEntity monitors = TestDb.category("Мониторы");
        TestDb.product("Мышь", "25.00", peripherals);
        TestDb.product("Клавиатура", "60.00", peripherals);
        TestDb.product("Монитор 24", "300.00", monitors);

        List<ProductEntity> products = productDao.getAllProductsByCategoryId(peripherals.getId());

        assertEquals(2, products.size());
        assertTrue(products.stream().allMatch(p -> p.getCategory().getId().equals(peripherals.getId())));
    }

    @Test
    void countProductsByCategoryIdCountsOnlyThatCategory() {
        CategoryEntity peripherals = TestDb.category("Периферия");
        CategoryEntity audio = TestDb.category("Аудио");
        TestDb.product("Мышь", "25.00", peripherals);
        TestDb.product("Клавиатура", "60.00", peripherals);

        assertEquals(2L, productDao.countProductsByCategoryId(peripherals.getId()));
        assertEquals(0L, productDao.countProductsByCategoryId(audio.getId()));
    }

    @Test
    void getProductReturnsPersistedProductOrNull() {
        CategoryEntity peripherals = TestDb.category("Периферия");
        ProductEntity saved = TestDb.product("Мышь", "25.00", peripherals);

        ProductEntity found = productDao.getProduct(saved.getId());

        assertNotNull(found);
        assertEquals("Мышь", found.getName());
        assertEquals("25.00", found.getPrice().toPlainString());
        assertEquals(peripherals.getId(), found.getCategory().getId());
        assertNull(productDao.getProduct(saved.getId() + 1000));
    }

    @Test
    void getAllProductsReturnsAllProducts() {
        CategoryEntity peripherals = TestDb.category("Периферия");
        CategoryEntity monitors = TestDb.category("Мониторы");
        TestDb.product("Мышь", "25.00", peripherals);
        TestDb.product("Монитор 24", "300.00", monitors);

        List<ProductEntity> products = productDao.getAllProducts();

        assertEquals(2, products.size());
    }

    @Test
    void addProductPersistsProduct() {
        CategoryEntity audio = TestDb.category("Аудио");
        ProductEntity product = new ProductEntity("Наушники", new java.math.BigDecimal("150.00"), "Беспроводные", audio);

        productDao.addProduct(product);

        assertNotNull(product.getId());
        ProductEntity found = productDao.getProduct(product.getId());
        assertNotNull(found);
        assertEquals("Наушники", found.getName());
        assertEquals("150.00", found.getPrice().toPlainString());
        assertEquals(audio.getId(), found.getCategory().getId());
    }

    @Test
    void updateProductPersistsChanges() {
        CategoryEntity peripherals = TestDb.category("Периферия");
        ProductEntity saved = TestDb.product("Клавиатура", "60.00", peripherals);
        saved.setName("Клавиатура Pro");
        saved.setPrice(new java.math.BigDecimal("70.00"));
        saved.setDescription("Обновлённое описание");

        productDao.updateProduct(saved);

        ProductEntity found = productDao.getProduct(saved.getId());
        assertEquals("Клавиатура Pro", found.getName());
        assertEquals("70.00", found.getPrice().toPlainString());
        assertEquals("Обновлённое описание", found.getDescription());
    }

    @Test
    void deleteProductRemovesProduct() {
        CategoryEntity peripherals = TestDb.category("Периферия");
        ProductEntity saved = TestDb.product("Мышь", "25.00", peripherals);

        productDao.deleteProduct(saved);

        assertNull(productDao.getProduct(saved.getId()));
        assertTrue(productDao.getAllProducts().isEmpty());
    }
}
