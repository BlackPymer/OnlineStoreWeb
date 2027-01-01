package online_store_web.services;

import jakarta.persistence.PersistenceException;
import online_store_web.db.dao.OrderDao;
import online_store_web.db.dao.ProductDao;
import online_store_web.db.dao.UserDao;
import online_store_web.db.entities.CategoryEntity;
import online_store_web.db.entities.OrderEntity;
import online_store_web.db.entities.OrderItemEntity;
import online_store_web.db.entities.ProductEntity;
import online_store_web.db.entities.UserEntity;
import online_store_web.dto.orders.OrderDto;
import online_store_web.dto.orders.OrderListDto;
import online_store_web.exceptions.db.DataAccessException;
import online_store_web.exceptions.order.OrderCreatingException;
import online_store_web.exceptions.order.OrderLoadingException;
import online_store_web.exceptions.order.OrderNotFoundException;
import online_store_web.services.cart.Cart;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class OrderServiceTest {
    private OrderDao orderDao;
    private UserDao userDao;
    private ProductDao productDao;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderDao = mock(OrderDao.class);
        userDao = mock(UserDao.class);
        productDao = mock(ProductDao.class);
        orderService = new OrderService(orderDao, userDao, productDao);
    }

    private ProductEntity product(long id, String name, String price) {
        ProductEntity product = new ProductEntity(
                name,
                new BigDecimal(price),
                "description",
                mock(CategoryEntity.class)
        );
        product.setId(id);
        return product;
    }

    private Cart cartWith(long productId, int quantity) {
        Cart cart = new Cart();
        cart.addItem(productId, quantity);
        return cart;
    }

    @Test
    void createOrderSavesSnapshotAndReturnsId() {
        ProductEntity mouse = product(1L, "Мышь", "25.00");
        ProductEntity keyboard = product(2L, "Клавиатура", "60.00");
        when(productDao.getProduct(1L)).thenReturn(mouse);
        when(productDao.getProduct(2L)).thenReturn(keyboard);
        when(orderDao.saveWithCustomer(any(), eq("Алиса"), eq("alice@example.com"))).thenReturn(42L);
        Cart cart = new Cart();
        cart.addItem(1L, 3);
        cart.addItem(2L, 1);

        long id = orderService.createOrder(cart, "  Алиса  ", "Alice@Example.com");

        assertEquals(42L, id);
        ArgumentCaptor<OrderEntity> captor = ArgumentCaptor.forClass(OrderEntity.class);
        verify(orderDao).saveWithCustomer(captor.capture(), eq("Алиса"), eq("alice@example.com"));
        OrderEntity order = captor.getValue();
        assertEquals("Алиса", order.getBuyerName());
        assertEquals("Alice@Example.com", order.getBuyerEmail());
        assertEquals(0, new BigDecimal("135.00").compareTo(order.getTotal()));
        assertNotNull(order.getOrderDate());
        assertEquals(2, order.getItems().size());
        assertEquals("Клавиатура", order.getItems().get(0).getProductName());
        assertEquals(2L, order.getItems().get(0).getProductId());
        assertEquals(1, order.getItems().get(0).getQuantity());
        assertEquals(0, new BigDecimal("60.00").compareTo(order.getItems().get(0).getPrice()));
        assertEquals(0, new BigDecimal("60.00").compareTo(order.getItems().get(0).getLineTotal()));
        assertEquals("Мышь", order.getItems().get(1).getProductName());
        assertEquals(3, order.getItems().get(1).getQuantity());
        assertEquals(0, new BigDecimal("75.00").compareTo(order.getItems().get(1).getLineTotal()));
        assertSame(order, order.getItems().get(0).getOrder());
    }

    @Test
    void createOrderRejectsEmptyCart() {
        OrderCreatingException ex = assertThrows(OrderCreatingException.class,
                () -> orderService.createOrder(null, "Алиса", "alice@example.com"));
        assertEquals("корзина пуста", ex.getMessage());

        ex = assertThrows(OrderCreatingException.class,
                () -> orderService.createOrder(new Cart(), "Алиса", "alice@example.com"));
        assertEquals("корзина пуста", ex.getMessage());
        verifyNoInteractions(productDao, orderDao);
    }

    @Test
    void createOrderValidatesBuyerName() {
        Cart cart = cartWith(1L, 1);

        OrderCreatingException empty = assertThrows(OrderCreatingException.class,
                () -> orderService.createOrder(cart, "   ", "alice@example.com"));
        assertEquals("имя не может быть пустым", empty.getMessage());

        OrderCreatingException tooLong = assertThrows(OrderCreatingException.class,
                () -> orderService.createOrder(cart, "а".repeat(101), "alice@example.com"));
        assertEquals("имя не должно превышать 100 символов", tooLong.getMessage());
        verifyNoInteractions(productDao, orderDao);
    }

    @Test
    void createOrderValidatesEmail() {
        Cart cart = cartWith(1L, 1);
        for (String email : List.of("", "abc", "a@b", "a b@c.d", "a@@b.c", "@b.c", "a@")) {
            OrderCreatingException ex = assertThrows(OrderCreatingException.class,
                    () -> orderService.createOrder(cart, "Алиса", email));
            assertEquals("неверный email", ex.getMessage(), "email=" + email);
        }
        verifyNoInteractions(productDao, orderDao);
    }

    @Test
    void createOrderRejectsDeletedProductUsingCartNameSnapshot() {
        when(productDao.getProduct(1L)).thenReturn(null);
        Cart cart = new Cart();
        cart.addItem(1L, "Мышь", 2);

        OrderCreatingException ex = assertThrows(OrderCreatingException.class,
                () -> orderService.createOrder(cart, "Алиса", "alice@example.com"));

        assertEquals("товара «Мышь» больше нет в продаже", ex.getMessage());
        verifyNoInteractions(orderDao);
    }

    @Test
    void createOrderRejectsDeletedProductWithoutNameSnapshot() {
        when(productDao.getProduct(1L)).thenReturn(null);

        OrderCreatingException ex = assertThrows(OrderCreatingException.class,
                () -> orderService.createOrder(cartWith(1L, 2), "Алиса", "alice@example.com"));

        assertEquals("товара больше нет в продаже", ex.getMessage());
        assertFalse(ex.getMessage().contains("ID"));
        verifyNoInteractions(orderDao);
    }

    @Test
    void createOrderWrapsDataAccessException() {
        when(productDao.getProduct(1L)).thenThrow(new DataAccessException("db down", new RuntimeException()));

        OrderCreatingException ex = assertThrows(OrderCreatingException.class,
                () -> orderService.createOrder(cartWith(1L, 1), "Алиса", "alice@example.com"));

        assertEquals("Не удалось оформить заказ", ex.getMessage());
        verifyNoInteractions(orderDao);
    }

    @Test
    void getAllOrdersMapsHeaderAndItems() {
        Date date = new Date(1_000_000L);
        UserEntity user = new UserEntity("bob@example.com");
        user.setName("Боб");
        OrderEntity order = new OrderEntity(user, "Бобби", "BOB@example.com", date, new BigDecimal("90.00"));
        order.setId(5L);
        order.addItem(new OrderItemEntity(2L, "Мышь", new BigDecimal("25.00"), 3, new BigDecimal("75.00")));
        order.addItem(new OrderItemEntity(3L, "Коврик", new BigDecimal("15.00"), 1, new BigDecimal("15.00")));
        when(orderDao.getAllOrders()).thenReturn(List.of(order));

        OrderListDto result = orderService.getAllOrders();

        assertEquals(1, result.orders().size());
        OrderDto dto = result.orders().get(0);
        assertEquals(5L, dto.id());
        assertEquals("Бобби", dto.buyerName());
        assertEquals("BOB@example.com", dto.buyerEmail());
        assertEquals(new SimpleDateFormat("dd.MM.yyyy HH:mm").format(date), dto.createdAtFormatted());
        assertEquals("90.00 руб.", dto.totalFormatted());
        assertEquals(2, dto.items().size());
        assertEquals("Коврик", dto.items().get(0).productName());
        assertEquals("15.00 руб.", dto.items().get(0).priceFormatted());
        assertEquals("15.00 руб.", dto.items().get(0).lineTotalFormatted());
        assertEquals("Мышь", dto.items().get(1).productName());
        assertEquals("75.00 руб.", dto.items().get(1).lineTotalFormatted());
    }

    @Test
    void getAllOrdersReturnsEmptyList() {
        when(orderDao.getAllOrders()).thenReturn(List.of());

        assertTrue(orderService.getAllOrders().orders().isEmpty());
    }

    @Test
    void getAllOrdersWrapsDataAccessException() {
        when(orderDao.getAllOrders()).thenThrow(new DataAccessException("db down", new RuntimeException()));

        OrderLoadingException ex = assertThrows(OrderLoadingException.class, () -> orderService.getAllOrders());

        assertEquals("Не удалось загрузить заказы", ex.getMessage());
        assertInstanceOf(DataAccessException.class, ex.getCause());
    }

    @Test
    void getAllOrdersWrapsPersistenceException() {
        when(orderDao.getAllOrders()).thenThrow(new PersistenceException("boom"));

        OrderLoadingException ex = assertThrows(OrderLoadingException.class, () -> orderService.getAllOrders());

        assertEquals("Не удалось загрузить заказы", ex.getMessage());
        assertInstanceOf(PersistenceException.class, ex.getCause());
    }

    @Test
    void getOrderReturnsExistingOrder() {
        OrderEntity order = new OrderEntity(new UserEntity("bob@example.com"), "Боб", "bob@example.com",
                new Date(0), new BigDecimal("60.00"));
        order.setId(7L);
        order.addItem(new OrderItemEntity(1L, "Клавиатура", new BigDecimal("60.00"), 1, new BigDecimal("60.00")));
        when(orderDao.getOrderById(7L)).thenReturn(order);

        OrderDto dto = orderService.getOrder(7L);

        assertEquals(7L, dto.id());
        assertEquals("60.00 руб.", dto.totalFormatted());
        assertEquals("Клавиатура", dto.items().get(0).productName());
    }

    @Test
    void getOrderThrowsNotFound() {
        when(orderDao.getOrderById(99L)).thenReturn(null);

        OrderNotFoundException ex = assertThrows(OrderNotFoundException.class, () -> orderService.getOrder(99L));
        assertEquals("не найдено", ex.getMessage());
    }

    @Test
    void getOrderWrapsDataAccessException() {
        when(orderDao.getOrderById(1L)).thenThrow(new PersistenceException("boom"));

        OrderLoadingException ex = assertThrows(OrderLoadingException.class, () -> orderService.getOrder(1L));
        assertEquals("Не удалось загрузить заказ", ex.getMessage());
    }
}
