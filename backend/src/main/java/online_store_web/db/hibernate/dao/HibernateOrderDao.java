package online_store_web.db.hibernate.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import online_store_web.db.dao.OrderDao;
import online_store_web.db.entities.OrderEntity;
import online_store_web.db.entities.UserEntity;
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
    public long saveWithCustomer(OrderEntity order, String buyerName, String normalizedEmail) {
        try (EntityManager em = HibernateUtil.open()) {
            em.getTransaction().begin();
            try {
                List<UserEntity> found = em.createQuery(
                                "SELECT u FROM UserEntity u WHERE lower(u.email) = :email", UserEntity.class)
                        .setParameter("email", normalizedEmail)
                        .setMaxResults(1)
                        .getResultList();

                UserEntity user;
                if (found.isEmpty()) {
                    user = new UserEntity(normalizedEmail);
                    user.setName(buyerName);
                    em.persist(user);
                } else {
                    user = found.get(0);
                    user.setName(buyerName);
                }

                order.setUser(user);
                em.persist(order);
                em.getTransaction().commit();
                return order.getId();
            } catch (Exception e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
                throw e;
            }
        } catch (PersistenceException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    @Override
    public OrderEntity getOrderById(long id) {
        try (EntityManager em = HibernateUtil.open()) {
            List<OrderEntity> orders = em.createQuery(
                            "SELECT DISTINCT o FROM OrderEntity o LEFT JOIN FETCH o.items WHERE o.id = :id",
                            OrderEntity.class)
                    .setParameter("id", id)
                    .getResultList();
            return orders.isEmpty() ? null : orders.get(0);
        } catch (PersistenceException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    @Override
    public List<OrderEntity> getOrderHistoryByUserId(long userId) {
        try (EntityManager em = HibernateUtil.open()) {
            return em.createQuery(
                            "SELECT DISTINCT o FROM OrderEntity o LEFT JOIN FETCH o.items " +
                                    "WHERE o.user.id = :userId ORDER BY o.orderDate DESC, o.id DESC",
                            OrderEntity.class)
                    .setParameter("userId", userId)
                    .getResultList();
        } catch (PersistenceException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    @Override
    public List<OrderEntity> getAllOrders() {
        try (EntityManager em = HibernateUtil.open()) {
            return em.createQuery(
                            "SELECT DISTINCT o FROM OrderEntity o LEFT JOIN FETCH o.items " +
                                    "ORDER BY o.orderDate DESC, o.id DESC",
                            OrderEntity.class)
                    .getResultList();
        } catch (PersistenceException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }
}
