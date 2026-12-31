package online_store_web.integration;

import online_store_web.db.entities.CategoryEntity;
import online_store_web.db.hibernate.dao.HibernateCategoryDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HibernateCategoryDaoIntegrationTest {
    private final HibernateCategoryDao categoryDao = new HibernateCategoryDao();

    @BeforeEach
    void setUp() {
        TestDb.clear();
    }

    @Test
    void getAllCategoriesReturnsPersistedCategories() {
        TestDb.category("Периферия");
        TestDb.category("Аудио");

        List<CategoryEntity> categories = categoryDao.getAllCategories();

        assertEquals(2, categories.size());
        assertTrue(categories.stream().anyMatch(c -> "Периферия".equals(c.getName())));
        assertTrue(categories.stream().anyMatch(c -> "Аудио".equals(c.getName())));
    }

    @Test
    void getCategoryByIdReturnsCategoryOrNull() {
        CategoryEntity saved = TestDb.category("Мониторы");

        CategoryEntity found = categoryDao.getCategoryById(saved.getId());

        assertNotNull(found);
        assertEquals("Мониторы", found.getName());
        assertNull(categoryDao.getCategoryById(saved.getId() + 1000));
    }

    @Test
    void addCategoryPersistsCategory() {
        CategoryEntity category = new CategoryEntity("Аудио");

        categoryDao.addCategory(category);

        assertNotNull(category.getId());
        assertEquals("Аудио", categoryDao.getCategoryById(category.getId()).getName());
    }

    @Test
    void updateCategoryChangesName() {
        CategoryEntity saved = TestDb.category("Старое имя");
        saved.setName("Новое имя");

        categoryDao.updateCategory(saved);

        assertEquals("Новое имя", categoryDao.getCategoryById(saved.getId()).getName());
    }

    @Test
    void deleteCategoryRemovesCategory() {
        CategoryEntity saved = TestDb.category("Аудио");

        categoryDao.deleteCategory(saved.getId().intValue());

        assertNull(categoryDao.getCategoryById(saved.getId()));
    }
}
