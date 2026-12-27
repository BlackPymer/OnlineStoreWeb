package online_store_web.db.hibernate.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import online_store_web.db.dao.ProductDao;
import online_store_web.db.entities.ProductEntity;
import online_store_web.db.hibernate.HibernateUtil;
import online_store_web.exceptions.db.DataAccessException;

import java.util.List;

public class HibernateProductDao implements ProductDao {
    @Override
    public List<ProductEntity> getAllProducts() {
        return List.of();
    }

    @Override
    public List<ProductEntity> getAllProductsByCategoryId(long categoryId) {
        try (EntityManager em = HibernateUtil.open()) {
            return em.createQuery("SELECT p FROM ProductEntity p WHERE p.category.id = :categoryId", ProductEntity.class)
                    .setParameter("categoryId", categoryId)
                    .getResultList();
        } catch (PersistenceException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    @Override
    public void addProduct(ProductEntity product) {

    }

    @Override
    public void deleteProduct(ProductEntity product) {

    }

    @Override
    public void updateProduct(ProductEntity product) {

    }

    @Override
    public Long countProductsByCategoryId(long categoryId) {
        try (EntityManager em = HibernateUtil.open()) {
            return em.createQuery("SELECT COUNT(*) FROM ProductEntity WHERE category.id = :categoryId", Long.class)
                    .setParameter("categoryId", categoryId)
                    .getSingleResult();

        } catch (PersistenceException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    @Override
    public ProductEntity getProduct(long id) {
        try (EntityManager em = HibernateUtil.open()) {
            return em.find(ProductEntity.class, id);
        } catch (PersistenceException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }
}
