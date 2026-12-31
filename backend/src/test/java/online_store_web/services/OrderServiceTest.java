package online_store_web.services;

import jakarta.persistence.PersistenceException;
import online_store_web.db.dao.OrderDao;
import online_store_web.db.dao.ProductDao;
import online_store_web.db.dao.UserDao;
import online_store_web.db.entities.CategoryEntity;
import online_store_web.db.entities.OrderEntity;
import online_store_web.db.entities.ProductEntity;
import online_store_web.db.entities.UserEntity;
import online_store_web.dto.orders.OrderDto;
import online_store_web.dto.orders.OrderListDto;
import online_store_web.exceptions.db.DataAccessException;
import online_store_web.exceptions.order.OrderCreatingException;
import online_store_web.exceptions.order.OrderLoadingException;
import online_store_web.services.cart.Cart;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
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

    @Test
    void createOrdersFromCartSavesOrderForEachCartItem() {
        UserEntity user = new UserEntity("bob@example.com");
        user.setName("Боб");
        ProductEntity mouse = product(1L, "Мышь", "25.00");
        ProductEntity keyboard = product(2L, "Клавиатура", "60.00");
        when(userDao.findByEmail("bob@example.com")).thenReturn(user);
        when(productDao.getProduct(1L)).thenReturn(mouse);
        when(productDao.getProduct(2L)).thenReturn(keyboard);
        Cart cart = new Cart();
        cart.addItem(1L, 3);
        cart.addItem(2L, 1);
        String token = TokenWorker.generateToken(user);

        orderService.createOrdersFromCart(cart, token);

        ArgumentCaptor<OrderEntity> captor = ArgumentCaptor.forClass(OrderEntity.class);
        verify(orderDao, times(2)).save(captor.capture());
        OrderEntity first = captor.getAllValues().get(0);
        OrderEntity second = captor.getAllValues().get(1);
        assertEquals(3, first.getQuantity());
        assertEquals(new BigDecimal("25.00"), first.getPrice());
        assertSame(mouse, first.getProduct());
        assertSame(user, first.getUser());
        assertNotNull(first.getOrderDate());
        assertEquals(1, second.getQuantity());
        assertEquals(new BigDecimal("60.00"), second.getPrice());
        assertSame(keyboard, second.getProduct());
    }

    @Test
    void createOrdersFromCartRejectsInvalidToken() {
        assertThrows(OrderCreatingException.class,
                () -> orderService.createOrdersFromCart(new Cart(), "invalid-token"));
        verifyNoInteractions(userDao, productDao, orderDao);
    }

    @Test
    void createOrdersFromCartWrapsDataAccessException() {
        UserEntity user = new UserEntity("bob@example.com");
        String token = TokenWorker.generateToken(user);
        when(userDao.findByEmail("bob@example.com"))
                .thenThrow(new DataAccessException("db down", new RuntimeException()));

        assertThrows(OrderCreatingException.class, () -> orderService.createOrdersFromCart(new Cart(), token));
        verifyNoInteractions(productDao, orderDao);
    }

    @Test
    void getAllOrdersMapsEntitiesToDtos() {
        CategoryEntity category = mock(CategoryEntity.class);
        when(category.getId()).thenReturn(1L);
        when(category.getName()).thenReturn("Периферия");
        ProductEntity product = product(7L, "Мышь", "25.00");
        UserEntity user = new UserEntity("bob@example.com");
        user.setName("Боб");
        Date date = new Date(1_000L);
        OrderEntity order = new OrderEntity(3, date, new BigDecimal("25.00"), user, product);
        when(orderDao.getAllOrders()).thenReturn(List.of(order));

        OrderListDto result = orderService.getAllOrders();

        assertEquals(1, result.orders().size());
        OrderDto dto = result.orders().get(0);
        assertEquals(0L, dto.orderId());
        assertEquals(0L, dto.userId());
        assertEquals(7L, dto.productId());
        assertEquals("Мышь", dto.productName());
        assertEquals("Боб", dto.username());
        assertEquals("bob@example.com", dto.email());
        assertEquals(3, dto.quantity());
        assertEquals(new BigDecimal("25.00"), dto.price());
        assertEquals(date, dto.order_date());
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
}
