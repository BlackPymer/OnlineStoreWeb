package online_store_web.dto.orders;

import java.util.List;

public record OrderListDto(List<OrderDto> orders) {
    public List<OrderDto> getOrders() {
        return orders;
    }
}
