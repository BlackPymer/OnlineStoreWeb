package online_store_web.integration;

import online_store_web.db.entities.CategoryEntity;
import online_store_web.db.entities.ProductEntity;
import online_store_web.db.entities.UserEntity;
import online_store_web.dto.catalog.CategoryList;
import online_store_web.dto.catalog.ProductDto;
import online_store_web.dto.catalog.ProductList;
import online_store_web.dto.cart.CartProductList;
import online_store_web.dto.cart.CartRequestData;
import online_store_web.dto.orders.OrderDto;
import online_store_web.dto.orders.OrderListDto;
import online_store_web.exceptions.cart.CartException;
import online_store_web.exceptions.cart.CartWrongInputException;
import online_store_web.exceptions.catalog.ProductNotFoundException;
import online_store_web.exceptions.order.OrderCreatingException;
import online_store_web.services.OrderService;
import online_store_web.services.TokenWorker;
import online_store_web.services.auth.AuthService;
import online_store_web.services.cart.Cart;
import online_store_web.services.cart.CartService;
import online_store_web.services.catalog.CatalogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class BackendServicesIntegrationTest {
    private final CatalogService catalogService = new CatalogService();
    private final CartService cartService = new CartService();
    private final OrderService orderService = new OrderService();
    private final AuthService authService = new AuthService();

    private CategoryEntity peripherals;
    private CategoryEntity monitors;
    private CategoryEntity audio;
    private ProductEntity keyboard;
    private ProductEntity mouse;
    private UserEntity bob;

    @BeforeEach
    void setUp() {
        TestDb.clear();
        audio = TestDb.category("Аудио");
        monitors = TestDb.category("Мониторы");
        peripherals = TestDb.category("Периферия");
        keyboard = TestDb.product("Клавиатура", "60.00", peripherals);
        mouse = TestDb.product("Мышь", "25.00", peripherals);
        TestDb.product("Монитор 24", "300.00", monitors);
        bob = TestDb.user("Боб", "bob@example.com");
        TestDb.order(2, "60.00", new Date(1_000L), bob, keyboard);
    }

    @Test
    void catalogReturnsSortedCategoriesWithCountsAndSortedProducts() {
        CategoryList categories = catalogService.getCategories();

        assertEquals(3, categories.categories().size());
        assertEquals("Аудио", categories.categories().get(0).getName());
        assertEquals(0, categories.categories().get(0).getProductsCount());
        assertEquals("Мониторы", categories.categories().get(1).getName());
        assertEquals(1, categories.categories().get(1).getProductsCount());
        assertEquals("Периферия", categories.categories().get(2).getName());
        assertEquals(2, categories.categories().get(2).getProductsCount());

        ProductList products = catalogService.getCategoryProducts(peripherals.getId());
        assertEquals(2, products.products().size());
        assertEquals("Клавиатура", products.products().get(0).name());
        assertEquals("60.00 руб.", products.products().get(0).priceFormatted());
        assertEquals("Мышь", products.products().get(1).name());
        assertEquals("Периферия", catalogService.getProduct(mouse.getId()).categoryName());
    }

    @Test
    void catalogServiceCanAddUpdateAndDeleteProductWithRealDaos() {
        long id = catalogService.addProduct(new ProductDto(
                0L, "Наушники", "Беспроводные", "150.00 руб.", audio.getId(), "Аудио"));
        assertNotNull(catalogService.getProduct(id));
        assertEquals("Наушники", catalogService.getProduct(id).name());

        catalogService.updateProduct(new ProductDto(
                id, "Наушники Pro", "Беспроводные", "170.00 руб.", audio.getId(), "Аудио"));
        assertEquals("170.00 руб.", catalogService.getProduct(id).priceFormatted());

        catalogService.deleteProduct(id);
        assertThrows(ProductNotFoundException.class, () -> catalogService.getProduct(id));
    }

    @Test
    void cartUsesLiveCatalogPricesAndRejectsQuantityOverHundred() {
        Cart cart = new Cart();
        cartService.addToCart(new CartRequestData(cart, mouse.getId(), 3));
        cartService.addToCart(new CartRequestData(cart, keyboard.getId(), 1));

        CartProductList result = cartService.showCart(cart);

        assertEquals("135.00 руб.", result.totalFormatted());
        assertFalse(result.removedMissingProducts());
        assertEquals("Клавиатура", result.products().get(0).getName());
        assertEquals("75.00 руб.", result.products().get(1).getLineTotalFormatted());

        assertThrows(CartWrongInputException.class,
                () -> cartService.addToCart(new CartRequestData(cart, mouse.getId(), 98)));
        assertEquals(3, cart.getItemQuantity(mouse.getId()));
    }

    @Test
    void orderServiceCreatesOrderAndUpdatesExistingCustomerByName() {
        Cart cart = new Cart();
        cart.addItem(mouse.getId(), 2);

        long id = orderService.createOrder(cart, "Бобби", "BOB@example.com");

        OrderDto order = orderService.getOrder(id);
        assertEquals("Бобби", order.buyerName());
        assertEquals("BOB@example.com", order.buyerEmail());
        assertEquals("50.00 руб.", order.totalFormatted());
        assertEquals(1, order.items().size());
        assertEquals("Мышь", order.items().get(0).productName());
        assertEquals(2, order.items().get(0).quantity());
        assertEquals("50.00 руб.", order.items().get(0).lineTotalFormatted());

        OrderListDto orders = orderService.getAllOrders();
        assertEquals(2, orders.orders().size());
        assertEquals(1, TestDb.count("UserEntity"));
        assertEquals("Бобби", new online_store_web.db.hibernate.dao.HibernateUserDao()
                .findByEmail("bob@example.com").getName());
    }

    @Test
    void orderServiceCreatesNewCustomerAndRejectsDeletedProduct() {
        Cart cart = new Cart();
        cart.addItem(keyboard.getId(), "Клавиатура", 1);
        long id = orderService.createOrder(cart, "Алиса", "alice@example.com");
        assertEquals("Алиса", orderService.getOrder(id).buyerName());

        Cart broken = new Cart();
        cartService.addToCart(new CartRequestData(broken, keyboard.getId(), 2));
        catalogService.deleteProduct(keyboard.getId());
        OrderCreatingException ex = assertThrows(OrderCreatingException.class,
                () -> orderService.createOrder(broken, "Алиса", "alice@example.com"));
        assertEquals("товара «Клавиатура» больше нет в продаже", ex.getMessage());
        assertTrue(broken.hasItem(keyboard.getId()));
        assertEquals(2, orderService.getAllOrders().orders().size());
    }

    @Test
    void updateCartRejectsMissingPositionAndRemovesDeletedProduct() {
        Cart cart = new Cart();
        cartService.addToCart(new CartRequestData(cart, mouse.getId(), 2));
        cartService.addToCart(new CartRequestData(cart, keyboard.getId(), 1));

        CartException missing = assertThrows(CartException.class,
                () -> cartService.updateCart(new CartRequestData(cart, 9999L, 3)));
        assertEquals("товар не найден в корзине", missing.getMessage());
        assertEquals(2, cart.getItemQuantity(mouse.getId()));
        assertFalse(cart.hasItem(9999L));

        catalogService.deleteProduct(mouse.getId());
        assertTrue(cartService.updateCart(new CartRequestData(cart, mouse.getId(), 5)));
        assertFalse(cart.hasItem(mouse.getId()));
        assertTrue(cart.hasItem(keyboard.getId()));

        long orderId = orderService.createOrder(cart, "Алиса", "alice@example.com");
        assertEquals("Клавиатура", orderService.getOrder(orderId).items().get(0).productName());
        assertEquals(1, orderService.getOrder(orderId).items().size());
    }

    @Test
    void authServiceReturnsTokenThatDecryptsToExistingUserEmail() throws Exception {
        String token = authService.login(new online_store_web.dto.auth.LoginRequest("bob@example.com")).token();

        assertEquals("bob@example.com", TokenWorker.decryptToken(token));
    }

    @Test
    void authServiceCreatesNewBuyerWithDefaultName() throws Exception {
        String token = authService.login(new online_store_web.dto.auth.LoginRequest("  New@Example.com ")).token();

        assertEquals("new@example.com", TokenWorker.decryptToken(token));
        UserEntity created = new online_store_web.db.hibernate.dao.HibernateUserDao().findByEmail("NEW@example.com");
        assertNotNull(created);
        assertEquals("Покупатель", created.getName());
        assertEquals(2, TestDb.count("UserEntity"));
    }
}
