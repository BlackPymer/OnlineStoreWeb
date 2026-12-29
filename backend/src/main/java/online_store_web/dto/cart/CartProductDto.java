package online_store_web.dto.cart;

public class CartProductDto {
    private final long productId;
    private final String name;
    private final String priceFormatted;
    private final int quantity;
    private final String lineTotalFormatted;

    public CartProductDto(long productId, String name, String priceFormatted, int quantity, String lineTotalFormatted) {
        this.productId = productId;
        this.name = name;
        this.priceFormatted = priceFormatted;
        this.quantity = quantity;
        this.lineTotalFormatted = lineTotalFormatted;
    }

    public long getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public String getPriceFormatted() {
        return priceFormatted;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getLineTotalFormatted() {
        return lineTotalFormatted;
    }
}
