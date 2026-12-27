package online_store_web.dto.catalog;

import java.math.BigDecimal;

public record ProductDto(long id, String name, String description, BigDecimal price) {
}
