package online_store_web.dto.catalog;

public class CategoryDto {
    private final long id;
    private final String name;
    private final long productsCount;

    public CategoryDto(long id, String name, long productsCount) {
        this.id = id;
        this.name = name;
        this.productsCount = productsCount;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public long getProductsCount() {
        return productsCount;
    }
}
