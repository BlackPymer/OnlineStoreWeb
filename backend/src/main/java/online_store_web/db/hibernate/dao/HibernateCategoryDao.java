package online_store_web.db.hibernate.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import online_store_web.db.dao.CategoryDao;
import online_store_web.db.entities.CategoryEntity;
import online_store_web.db.hibernate.HibernateUtil;
import online_store_web.exceptions.db.DataAccessException;

import java.util.List;

public class HibernateCategoryDao implements CategoryDao {
    @Override
    public List<CategoryEntity> getAllCategories() throws DataAccessException {
        try (EntityManager em = HibernateUtil.open()) {
            return em.createQuery("SELECT c FROM CategoryEntity c", CategoryEntity.class).getResultList();
        } catch (PersistenceException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    @Override
    public CategoryEntity getCategoryById(int categoryId) {
        return null;
    }

    @Override
    public void addCategory(CategoryEntity category) {

    }

    @Override
    public void updateCategory(CategoryEntity category) {

    }

    @Override
    public void deleteCategory(int categoryId) {

    }
}
