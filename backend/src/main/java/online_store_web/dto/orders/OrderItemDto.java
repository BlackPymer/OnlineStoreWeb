package online_store_web.dto.orders;

public record OrderItemDto(
        long productId,
        String productName,
        int quantity,
        String priceFormatted,
        String lineTotalFormatted
) {
    public long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getPriceFormatted() {
        return priceFormatted;
    }

    public String getLineTotalFormatted() {
        return lineTotalFormatted;
    }
}
