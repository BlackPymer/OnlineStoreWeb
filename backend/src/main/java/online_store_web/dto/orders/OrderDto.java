package online_store_web.dto.orders;

import java.util.List;

public record OrderDto(
        long id,
        String buyerName,
        String buyerEmail,
        String createdAtFormatted,
        String totalFormatted,
        List<OrderItemDto> items
) {
    public long getId() {
        return id;
    }

    public String getBuyerName() {
        return buyerName;
    }

    public String getBuyerEmail() {
        return buyerEmail;
    }

    public String getCreatedAtFormatted() {
        return createdAtFormatted;
    }

    public String getTotalFormatted() {
        return totalFormatted;
    }

    public List<OrderItemDto> getItems() {
        return items;
    }
}
