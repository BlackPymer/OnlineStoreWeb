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
    public CategoryEntity getCategoryById(long categoryId) {
        try(EntityManager em = HibernateUtil.open()){
               return em.find(CategoryEntity.class, categoryId);
        }
        catch (PersistenceException e){
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    @Override
    public void addCategory(CategoryEntity category) {
        try (EntityManager em = HibernateUtil.open()) {
            em.getTransaction().begin();
            try {
                em.persist(category);
                em.getTransaction().commit();
            } catch (Exception e) {
                em.getTransaction().rollback();
                throw e;
            }
        } catch (PersistenceException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    @Override
    public void updateCategory(CategoryEntity category) {
        try (EntityManager em = HibernateUtil.open()) {
            em.getTransaction().begin();
            try {
                em.merge(category);
                em.getTransaction().commit();
            } catch (Exception e) {
                em.getTransaction().rollback();
                throw e;
            }
        } catch (PersistenceException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    @Override
    public void deleteCategory(int categoryId) {
        try (EntityManager em = HibernateUtil.open()) {
            em.getTransaction().begin();
            try {
                CategoryEntity category = em.find(CategoryEntity.class, (long) categoryId);
                if (category != null) {
                    em.remove(category);
                }
                em.getTransaction().commit();
            } catch (Exception e) {
                em.getTransaction().rollback();
                throw e;
            }
        } catch (PersistenceException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }
}
