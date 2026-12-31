package online_store_web.services.cart;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CartTest {

    @Test
    void addItemSumsQuantity() {
        Cart cart = new Cart();
        cart.addItem(1L, 3);
        cart.addItem(1L, 2);

        assertEquals(5, cart.getItemQuantity(1L));
    }

    @Test
    void getItemQuantityReturnsZeroForMissingItem() {
        Cart cart = new Cart();

        assertEquals(0, cart.getItemQuantity(99L));
    }

    @Test
    void updateItemQuantityReplacesValue() {
        Cart cart = new Cart();
        cart.addItem(1L, 3);

        cart.updateItemQuantity(1L, 7);

        assertEquals(7, cart.getItemQuantity(1L));
    }

    @Test
    void removeItemDeletesPosition() {
        Cart cart = new Cart();
        cart.addItem(1L, 3);
        cart.addItem(2L, 4);

        cart.removeItem(1L);

        assertNull(cart.getItems().get(1L));
        assertEquals(4, cart.getItemQuantity(2L));
    }

    @Test
    void clearRemovesAllItems() {
        Cart cart = new Cart();
        cart.addItem(1L, 3);
        cart.addItem(2L, 4);

        cart.clear();

        assertTrue(cart.getItems().isEmpty());
    }

    @Test
    void getItemsReturnsMutableMapWithStoredItems() {
        Cart cart = new Cart();
        cart.addItem(1L, 3);

        Map<Long, Integer> items = cart.getItems();

        assertEquals(Map.of(1L, 3), items);
    }
}
