package online_store_web.dto.catalog;

public record ProductDto(long id, String name, String description, String priceFormatted, long categoryId,
                         String categoryName) {
}
