package online_store_web.dto.cart;

import online_store_web.services.cart.Cart;

public record CartRequestData(Cart cart, Long productId, Integer quantity) {}