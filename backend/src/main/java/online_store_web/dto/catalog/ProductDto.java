package online_store_web.dto.catalog;

public record ProductDto(long id, String name, String description, String priceFormatted, long categoryId,
                         String categoryName) {
    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getPriceFormatted() {
        return priceFormatted;
    }

    public long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }
}
