package online_store_web.integration;

import online_store_web.db.entities.CategoryEntity;
import online_store_web.db.entities.OrderEntity;
import online_store_web.db.entities.ProductEntity;
import online_store_web.db.entities.UserEntity;
import online_store_web.db.hibernate.dao.HibernateOrderDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HibernateOrderDaoIntegrationTest {
    private final HibernateOrderDao orderDao = new HibernateOrderDao();

    @BeforeEach
    void setUp() {
        TestDb.clear();
    }

    @Test
    void saveStoresOrderAndGetByIdReturnsIt() {
        CategoryEntity category = TestDb.category("Периферия");
        UserEntity user = TestDb.user("Боб", "bob@example.com");
        ProductEntity product = TestDb.product("Клавиатура", "60.00", category);
        OrderEntity order = new OrderEntity(2, new Date(1_000L), new java.math.BigDecimal("60.00"), user, product);

        orderDao.save(order);

        List<OrderEntity> all = orderDao.getAllOrders();
        assertEquals(1, all.size());
        OrderEntity saved = all.get(0);
        OrderEntity found = orderDao.getOrderById(saved.getId());
        assertNotNull(found);
        assertEquals(2, found.getQuantity());
        assertEquals("60.00", found.getPrice().toPlainString());
        assertEquals("bob@example.com", found.getUser().getEmail());
        assertEquals("Клавиатура", found.getProduct().getName());
        assertNull(orderDao.getOrderById(saved.getId() + 1000));
    }

    @Test
    void getOrderHistoryByUserIdFiltersByUser() {
        CategoryEntity category = TestDb.category("Периферия");
        UserEntity bob = TestDb.user("Боб", "bob@example.com");
        UserEntity alice = TestDb.user("Алиса", "alice@example.com");
        ProductEntity mouse = TestDb.product("Мышь", "25.00", category);
        TestDb.order(3, "25.00", new Date(1_000L), bob, mouse);
        TestDb.order(1, "25.00", new Date(2_000L), bob, mouse);
        TestDb.order(2, "25.00", new Date(3_000L), alice, mouse);

        List<OrderEntity> bobOrders = orderDao.getOrderHistoryByUserId(bob.getId());
        List<OrderEntity> aliceOrders = orderDao.getOrderHistoryByUserId(alice.getId());

        assertEquals(2, bobOrders.size());
        assertTrue(bobOrders.stream().allMatch(o -> o.getUser().getId() == bob.getId()));
        assertEquals(1, aliceOrders.size());
        assertEquals(alice.getId(), aliceOrders.get(0).getUser().getId());
    }
}
