package online_store_web.dto.cart;

import java.util.List;

public record CartProductList(List<CartProductDto> products, String totalFormatted, boolean removedMissingProducts) {
}
