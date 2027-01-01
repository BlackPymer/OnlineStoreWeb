package online_store_web.services.cart;

import java.util.HashMap;
import java.util.Map;

public class Cart {
    private final Map<Long, Integer> items;
    /** Минимальный снимок названия позиции (только для пользовательских сообщений;
     *  цены всегда берутся из БД при показе корзины и оформлении). */
    private final Map<Long, String> productNames;

    public Cart() {
        items = new HashMap<>();
        productNames = new HashMap<>();
    }

    public void addItem(Long itemId, Integer quantity) {
        Integer lastQuantity = items.getOrDefault(itemId, 0);
        items.put(itemId, lastQuantity + quantity);
    }

    public void addItem(Long itemId, String productName, Integer quantity) {
        addItem(itemId, quantity);
        if (productName != null) {
            productNames.put(itemId, productName);
        }
    }

    public void removeItem(Long itemId) {
        items.remove(itemId);
        productNames.remove(itemId);
    }

    /** Убирает позицию и возвращает true, только если она реально была в корзине. */
    public boolean removeItemIfPresent(Long itemId) {
        boolean removed = items.remove(itemId) != null;
        productNames.remove(itemId);
        return removed;
    }

    public boolean hasItem(Long itemId) {
        return items.containsKey(itemId);
    }

    public void setProductName(Long itemId, String productName) {
        if (items.containsKey(itemId) && productName != null) {
            productNames.put(itemId, productName);
        }
    }

    public String getProductName(Long itemId) {
        return productNames.get(itemId);
    }

    public Integer getItemQuantity(Long itemId) {
        return items.getOrDefault(itemId, 0);
    }

    public Map<Long, Integer> getItems() {
        return items;
    }

    public void clear() {
        items.clear();
        productNames.clear();
    }

    public void updateItemQuantity(Long itemId, Integer quantity) {
        items.put(itemId, quantity);
    }
}
