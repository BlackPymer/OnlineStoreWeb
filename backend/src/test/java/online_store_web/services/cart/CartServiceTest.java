package online_store_web.services.cart;

import online_store_web.db.dao.ProductDao;
import online_store_web.db.entities.CategoryEntity;
import online_store_web.db.entities.ProductEntity;
import online_store_web.dto.cart.CartProductDto;
import online_store_web.dto.cart.CartProductList;
import online_store_web.dto.cart.CartRequestData;
import online_store_web.exceptions.cart.CartException;
import online_store_web.exceptions.cart.CartWrongInputException;
import online_store_web.exceptions.db.DataAccessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CartServiceTest {
    private ProductDao productDao;
    private CartService cartService;

    @BeforeEach
    void setUp() {
        productDao = mock(ProductDao.class);
        cartService = new CartService(productDao);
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
    void showCartCalculatesTotalsFormatsPricesAndSortsByName() {
        ProductEntity mouse = product(1L, "Мышь", "25.00");
        ProductEntity mat = product(2L, "Коврик", "15.00");
        when(productDao.getProduct(1L)).thenReturn(mouse);
        when(productDao.getProduct(2L)).thenReturn(mat);
        Cart cart = new Cart();
        cart.addItem(1L, 3);
        cart.addItem(2L, 1);

        CartProductList result = cartService.showCart(cart);

        assertFalse(result.removedMissingProducts());
        assertEquals("90.00 руб.", result.totalFormatted());
        assertTrue(cart.getItems().containsKey(1L));
        List<CartProductDto> items = result.products();
        assertEquals(2, items.size());
        assertEquals("Коврик", items.get(0).getName());
        assertEquals("15.00 руб.", items.get(0).getPriceFormatted());
        assertEquals(1, items.get(0).getQuantity());
        assertEquals("15.00 руб.", items.get(0).getLineTotalFormatted());
        assertEquals("Мышь", items.get(1).getName());
        assertEquals("25.00 руб.", items.get(1).getPriceFormatted());
        assertEquals(3, items.get(1).getQuantity());
        assertEquals("75.00 руб.", items.get(1).getLineTotalFormatted());
    }

    @Test
    void showCartWithEmptyCartDoesNotTouchDatabase() {
        CartProductList result = cartService.showCart(new Cart());

        assertTrue(result.products().isEmpty());
        assertEquals("0.00 руб.", result.totalFormatted());
        assertFalse(result.removedMissingProducts());
        verifyNoInteractions(productDao);
    }

    @Test
    void showCartRemovesDeletedProductsAndReportsIt() {
        when(productDao.getProduct(1L)).thenReturn(product(1L, "Мышь", "25.00"));
        when(productDao.getProduct(99L)).thenReturn(null);
        Cart cart = new Cart();
        cart.addItem(1L, 1);
        cart.addItem(99L, 4);

        CartProductList result = cartService.showCart(cart);

        assertTrue(result.removedMissingProducts());
        assertEquals("25.00 руб.", result.totalFormatted());
        assertEquals(1, result.products().size());
        assertEquals("Мышь", result.products().get(0).getName());
        assertFalse(cart.getItems().containsKey(99L));
    }

    @Test
    void showCartWrapsDataAccessException() {
        when(productDao.getProduct(1L)).thenThrow(new DataAccessException("db down", new RuntimeException()));
        Cart cart = new Cart();
        cart.addItem(1L, 1);

        CartException ex = assertThrows(CartException.class, () -> cartService.showCart(cart));

        assertEquals("Не удалось загрузить корзину", ex.getMessage());
    }

    @Test
    void addToCartAddsNewItem() {
        when(productDao.getProduct(1L)).thenReturn(product(1L, "Мышь", "25.00"));
        Cart cart = new Cart();

        cartService.addToCart(new CartRequestData(cart, 1L, 3));

        assertEquals(3, cart.getItemQuantity(1L));
        assertEquals("Мышь", cart.getProductName(1L));
    }

    @Test
    void addToCartSumsRepeatedItem() {
        when(productDao.getProduct(1L)).thenReturn(product(1L, "Мышь", "25.00"));
        Cart cart = new Cart();
        cart.addItem(1L, 2);

        cartService.addToCart(new CartRequestData(cart, 1L, 3));

        assertEquals(5, cart.getItemQuantity(1L));
    }

    @Test
    void addToCartRejectsQuantityOutsideRange() {
        Cart cart = new Cart();

        assertThrows(CartWrongInputException.class,
                () -> cartService.addToCart(new CartRequestData(cart, 1L, 0)));
        assertThrows(CartWrongInputException.class,
                () -> cartService.addToCart(new CartRequestData(cart, 1L, 101)));
        verifyNoInteractions(productDao);
        assertTrue(cart.getItems().isEmpty());
    }

    @Test
    void addToCartRejectsNullProductIdOrQuantity() {
        Cart cart = new Cart();

        assertThrows(CartWrongInputException.class,
                () -> cartService.addToCart(new CartRequestData(cart, null, 1)));
        assertThrows(CartWrongInputException.class,
                () -> cartService.addToCart(new CartRequestData(cart, 1L, null)));
        verifyNoInteractions(productDao);
    }

    @Test
    void addToCartRejectsWhenSumExceedsHundred() {
        when(productDao.getProduct(1L)).thenReturn(product(1L, "Мышь", "25.00"));
        Cart cart = new Cart();
        cart.addItem(1L, 5);

        assertThrows(CartWrongInputException.class,
                () -> cartService.addToCart(new CartRequestData(cart, 1L, 96)));

        assertEquals(5, cart.getItemQuantity(1L));
    }

    @Test
    void addToCartRejectsDeletedProduct() {
        when(productDao.getProduct(1L)).thenReturn(null);
        Cart cart = new Cart();

        CartException ex = assertThrows(CartException.class,
                () -> cartService.addToCart(new CartRequestData(cart, 1L, 1)));

        assertEquals("товар больше не продаётся", ex.getMessage());
        assertTrue(cart.getItems().isEmpty());
    }

    @Test
    void addToCartWrapsDataAccessException() {
        when(productDao.getProduct(1L)).thenThrow(new DataAccessException("db down", new RuntimeException()));
        Cart cart = new Cart();

        CartException ex = assertThrows(CartException.class,
                () -> cartService.addToCart(new CartRequestData(cart, 1L, 1)));

        assertEquals("Не удалось получить доступ к товарам", ex.getMessage());
        assertTrue(cart.getItems().isEmpty());
    }

    @Test
    void updateCartChangesQuantity() {
        when(productDao.getProduct(1L)).thenReturn(product(1L, "Мышь", "25.00"));
        Cart cart = new Cart();
        cart.addItem(1L, 2);

        cartService.updateCart(new CartRequestData(cart, 1L, 7));

        assertEquals(7, cart.getItemQuantity(1L));
    }

    @Test
    void updateCartRejectsInvalidQuantity() {
        Cart cart = new Cart();
        cart.addItem(1L, 2);

        assertThrows(CartWrongInputException.class,
                () -> cartService.updateCart(new CartRequestData(cart, 1L, 101)));
        assertThrows(CartWrongInputException.class,
                () -> cartService.updateCart(new CartRequestData(cart, 1L, null)));

        assertEquals(2, cart.getItemQuantity(1L));
        verifyNoInteractions(productDao);
    }

    @Test
    void updateCartRemovesDeletedProductAndReportsIt() {
        when(productDao.getProduct(1L)).thenReturn(null);
        Cart cart = new Cart();
        cart.addItem(1L, "Мышь", 2);

        boolean removedMissingProducts = cartService.updateCart(new CartRequestData(cart, 1L, 3));

        assertTrue(removedMissingProducts);
        assertFalse(cart.hasItem(1L));
        assertNull(cart.getProductName(1L));
    }

    @Test
    void updateCartRejectsPositionMissingFromCart() {
        Cart cart = new Cart();
        cart.addItem(2L, "Коврик", 4);

        CartWrongInputException ex = assertThrows(CartWrongInputException.class,
                () -> cartService.updateCart(new CartRequestData(cart, 1L, 3)));

        assertEquals("товар не найден в корзине", ex.getMessage());
        assertFalse(cart.hasItem(1L));
        assertEquals(4, cart.getItemQuantity(2L));
        verifyNoInteractions(productDao);
    }

    @Test
    void updateCartWrapsDataAccessException() {
        when(productDao.getProduct(1L)).thenThrow(new DataAccessException("db down", new RuntimeException()));
        Cart cart = new Cart();
        cart.addItem(1L, "Мышь", 2);

        CartException ex = assertThrows(CartException.class,
                () -> cartService.updateCart(new CartRequestData(cart, 1L, 3)));

        assertEquals("Не удалось получить доступ к товарам", ex.getMessage());
        assertEquals(2, cart.getItemQuantity(1L));
    }

    @Test
    void removeCartRemovesItem() {
        Cart cart = new Cart();
        cart.addItem(1L, "Мышь", 2);

        boolean removed = cartService.removeCart(new CartRequestData(cart, 1L, null));

        assertTrue(removed);
        assertFalse(cart.getItems().containsKey(1L));
        verifyNoInteractions(productDao);
    }

    @Test
    void removeCartReportsWhenPositionWasMissing() {
        Cart cart = new Cart();

        boolean removed = cartService.removeCart(new CartRequestData(cart, 1L, null));

        assertFalse(removed);
        verifyNoInteractions(productDao);
    }
}
