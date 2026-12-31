package online_store_web.db.hibernate.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import online_store_web.db.dao.OrderDao;
import online_store_web.db.entities.OrderEntity;
import online_store_web.db.hibernate.HibernateUtil;
import online_store_web.exceptions.db.DataAccessException;

import java.util.List;

public class HibernateOrderDao implements OrderDao {
    @Override
    public void save(OrderEntity order) {
        try (EntityManager em = HibernateUtil.open()) {
            em.getTransaction().begin();
            try {
                em.merge(order);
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
    public OrderEntity getOrderById(long id) {
        try (EntityManager em = HibernateUtil.open()) {
            return em.find(OrderEntity.class, id);
        } catch (PersistenceException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    @Override
    public List<OrderEntity> getOrderHistoryByUserId(long userId) {
        try (EntityManager em = HibernateUtil.open()) {
            return em.createQuery("SELECT o FROM OrderEntity o WHERE o.user.id = :userId", OrderEntity.class)
                    .setParameter("userId", userId)
                    .getResultList();
        } catch (PersistenceException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    @Override
    public List<OrderEntity> getAllOrders() {
        try (EntityManager em = HibernateUtil.open()) {
            return em.createQuery("SELECT o FROM OrderEntity o", OrderEntity.class).getResultList();
        } catch (PersistenceException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }
}
