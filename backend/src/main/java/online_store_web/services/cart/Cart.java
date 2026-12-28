package online_store_web.services.cart;

import java.util.Map;

public class Cart {
    private final Map<Long, Integer> items;
     public Cart() {
        items = new java.util.HashMap<>();
    }
    public void addItem(Long itemId, Integer quantity) {
        items.put(itemId, quantity);
    }
    public void removeItem(Long itemId) {
        items.remove(itemId);
    }
    public Integer getItemQuantity(Long itemId) {
        return items.getOrDefault(itemId, 0);
    }
    public Map<Long, Integer> getItems() {
        return items;
    }
    public void clear() {
        items.clear();
    }
}
