package online_store_web.dto.catalog;

public class ProductDto {
    private final long id;
    private final String name;
    private final String description;
    private final String priceFormatted;
    private final long categoryId;
    private final String categoryName;

    public ProductDto(long id, String name, String description, String priceFormatted,
                      long categoryId, String categoryName) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.priceFormatted = priceFormatted;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }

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
