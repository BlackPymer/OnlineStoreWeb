package online_store_web.integration;

import online_store_web.db.entities.CategoryEntity;
import online_store_web.db.entities.OrderEntity;
import online_store_web.db.entities.OrderItemEntity;
import online_store_web.db.entities.ProductEntity;
import online_store_web.db.entities.UserEntity;
import online_store_web.db.hibernate.dao.HibernateOrderDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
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
    void saveStoresOrderWithItemsAndGetByIdReturnsIt() {
        UserEntity user = TestDb.user("Боб", "bob@example.com");
        OrderEntity order = new OrderEntity(user, "Боб", "bob@example.com", new Date(1_000L), new BigDecimal("60.00"));
        order.addItem(new OrderItemEntity(1L, "Клавиатура", new BigDecimal("60.00"), 1, new BigDecimal("60.00")));

        orderDao.save(order);

        List<OrderEntity> all = orderDao.getAllOrders();
        assertEquals(1, all.size());
        OrderEntity saved = all.get(0);
        OrderEntity found = orderDao.getOrderById(saved.getId());
        assertNotNull(found);
        assertEquals("Боб", found.getBuyerName());
        assertEquals("bob@example.com", found.getBuyerEmail());
        assertEquals("60.00", found.getTotal().toPlainString());
        assertEquals(1, found.getItems().size());
        assertEquals("Клавиатура", found.getItems().get(0).getProductName());
        assertEquals(1, found.getItems().get(0).getQuantity());
        assertNull(orderDao.getOrderById(saved.getId() + 1000));
    }

    @Test
    void saveWithCustomerCreatesUserAndUpdatesNameForExistingEmailIgnoringCase() {
        OrderEntity first = new OrderEntity(null, "Боб", "bob@example.com", new Date(1_000L), new BigDecimal("25.00"));
        first.addItem(new OrderItemEntity(1L, "Мышь", new BigDecimal("25.00"), 1, new BigDecimal("25.00")));
        long firstId = orderDao.saveWithCustomer(first, "Боб", "bob@example.com");

        UserEntity alice = TestDb.user("Алиса", "alice@example.com");
        OrderEntity second = new OrderEntity(null, "Алиса Новая", "ALICE@example.com", new Date(2_000L), new BigDecimal("10.00"));
        second.addItem(new OrderItemEntity(2L, "Коврик", new BigDecimal("10.00"), 1, new BigDecimal("10.00")));
        long secondId = orderDao.saveWithCustomer(second, "Алиса Новая", "alice@example.com");

        assertTrue(firstId > 0);
        assertTrue(secondId > firstId);
        assertEquals(2, orderDao.getAllOrders().size());
        assertEquals("Боб", orderDao.getOrderById(firstId).getBuyerName());
        assertEquals("Алиса Новая", orderDao.getOrderById(secondId).getBuyerName());
        assertEquals("ALICE@example.com", orderDao.getOrderById(secondId).getBuyerEmail());
        assertEquals("Алиса Новая",
                new online_store_web.db.hibernate.dao.HibernateUserDao().findByEmail("alice@example.com").getName());
    }

    @Test
    void getOrderHistoryByUserIdFiltersByUserAndOrdersNewestFirst() {
        CategoryEntity category = TestDb.category("Периферия");
        UserEntity bob = TestDb.user("Боб", "bob@example.com");
        UserEntity alice = TestDb.user("Алиса", "alice@example.com");
        ProductEntity mouse = TestDb.product("Мышь", "25.00", category);
        TestDb.order(3, "25.00", new Date(1_000L), bob, mouse);
        TestDb.order(1, "25.00", new Date(3_000L), bob, mouse);
        TestDb.order(2, "25.00", new Date(2_000L), alice, mouse);

        List<OrderEntity> bobOrders = orderDao.getOrderHistoryByUserId(bob.getId());
        List<OrderEntity> aliceOrders = orderDao.getOrderHistoryByUserId(alice.getId());

        assertEquals(2, bobOrders.size());
        assertTrue(bobOrders.get(0).getOrderDate().after(bobOrders.get(1).getOrderDate()));
        assertTrue(bobOrders.stream().allMatch(o -> o.getUser().getId() == bob.getId()));
        assertEquals(1, aliceOrders.size());
        assertEquals(alice.getId(), aliceOrders.get(0).getUser().getId());
    }
}
