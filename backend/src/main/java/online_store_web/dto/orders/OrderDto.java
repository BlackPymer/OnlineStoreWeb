package online_store_web.dto.orders;

import java.math.BigDecimal;
import java.util.Date;

public record OrderDto(
        long orderId,
        long userId,
        long productId,

        String productName,
        String username,
        String email,

        int quantity,
        BigDecimal price,
        Date order_date
) {
}
