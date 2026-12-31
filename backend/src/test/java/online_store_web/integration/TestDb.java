package online_store_web.integration;

import jakarta.persistence.EntityManager;
import online_store_web.db.entities.CategoryEntity;
import online_store_web.db.entities.OrderEntity;
import online_store_web.db.entities.OrderItemEntity;
import online_store_web.db.entities.ProductEntity;
import online_store_web.db.entities.UserEntity;
import online_store_web.db.hibernate.HibernateUtil;

import java.math.BigDecimal;
import java.util.Date;

final class TestDb {
    private TestDb() {
    }

    static void clear() {
        try (EntityManager em = HibernateUtil.open()) {
            em.getTransaction().begin();
            em.createQuery("DELETE FROM OrderItemEntity").executeUpdate();
            em.createQuery("DELETE FROM OrderEntity").executeUpdate();
            em.createQuery("DELETE FROM ProductEntity").executeUpdate();
            em.createQuery("DELETE FROM UserEntity").executeUpdate();
            em.createQuery("DELETE FROM CategoryEntity").executeUpdate();
            em.getTransaction().commit();
        }
    }

    static <T> T persist(T entity) {
        try (EntityManager em = HibernateUtil.open()) {
            em.getTransaction().begin();
            em.persist(entity);
            em.getTransaction().commit();
            return entity;
        }
    }

    static CategoryEntity category(String name) {
        return persist(new CategoryEntity(name));
    }

    static UserEntity user(String name, String email) {
        UserEntity user = new UserEntity(email);
        user.setName(name);
        return persist(user);
    }

    static ProductEntity product(String name, String price, CategoryEntity category) {
        return persist(new ProductEntity(name, new BigDecimal(price), "description", category));
    }

    static OrderEntity order(int quantity, String price, Date date, UserEntity user, ProductEntity product) {
        BigDecimal unitPrice = new BigDecimal(price);
        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        OrderEntity order = new OrderEntity(user, user.getName(), user.getEmail(), date, lineTotal);
        order.addItem(new OrderItemEntity(product.getId(), product.getName(), unitPrice, quantity, lineTotal));
        return persist(order);
    }

    static long count(String entityName) {
        try (EntityManager em = HibernateUtil.open()) {
            return em.createQuery("SELECT COUNT(e) FROM " + entityName + " e", Long.class).getSingleResult();
        }
    }
}
