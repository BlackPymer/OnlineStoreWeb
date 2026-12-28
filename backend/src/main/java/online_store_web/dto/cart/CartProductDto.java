package online_store_web.dto.cart;

import java.math.BigDecimal;

public record CartProductDto(long productId, int quantity, BigDecimal price, String productName, String description) {
}
