package online_store_web.services.catalog;

import online_store_web.db.dao.CategoryDao;
import online_store_web.db.dao.ProductDao;
import online_store_web.db.entities.CategoryEntity;
import online_store_web.db.entities.ProductEntity;
import online_store_web.db.hibernate.dao.HibernateCategoryDao;
import online_store_web.db.hibernate.dao.HibernateProductDao;
import online_store_web.dto.catalog.CategoryDto;
import online_store_web.dto.catalog.CategoryList;
import online_store_web.dto.catalog.ProductDto;
import online_store_web.dto.catalog.ProductList;
import online_store_web.exceptions.catalog.CatalogLoadingException;
import online_store_web.exceptions.catalog.ProductNotFoundException;
import online_store_web.exceptions.db.DataAccessException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CatalogService {
    private final ProductDao productDao = new HibernateProductDao();
    private final CategoryDao categoryDao = new HibernateCategoryDao();

    public CategoryList getCategories() {
        try {
            List<CategoryEntity> categories = categoryDao.getAllCategories();
            categories.sort(Comparator.comparing(CategoryEntity::getName));
            List<CategoryDto> categoryDtoArrayList = new ArrayList<>(categories.size());
            for (CategoryEntity cur : categories) {
                long countProducts = productDao.countProductsByCategoryId(cur.getId());
                categoryDtoArrayList.add(new CategoryDto(cur.getId(), cur.getName(), countProducts));
            }
            return new CategoryList(categoryDtoArrayList);
        } catch (DataAccessException e) {
            throw new CatalogLoadingException(e.getMessage());
        }
    }

    public ProductList getCategoryProducts(long categoryId) {
        try {
            List<ProductEntity> products = productDao.getAllProductsByCategoryId(categoryId);
            products.sort(Comparator.comparing(ProductEntity::getName));
            List<ProductDto> productDtoArrayList = new ArrayList<>(products.size());
            for (ProductEntity cur : products) {
                productDtoArrayList.add(toProductDto(cur));
            }
            return new ProductList(productDtoArrayList);
        } catch (DataAccessException e) {
            throw new CatalogLoadingException(e.getMessage());
        }
    }

    public ProductDto getProduct(long productId) {
        try {
            ProductEntity productEntity = productDao.getProduct(productId);
            if (productEntity == null) {
                throw new ProductNotFoundException("Product not found");
            }
            return toProductDto(productEntity);
        } catch (DataAccessException e) {
            throw new CatalogLoadingException(e.getMessage());
        }
    }

    private ProductDto toProductDto(ProductEntity product) {
        CategoryEntity category = product.getCategory();
        return new ProductDto(
                product.getId(),
                product.getName(),
                product.getDescription(),
                formatPrice(product.getPrice()),
                category.getId(),
                category.getName()
        );
    }

    private String formatPrice(BigDecimal price) {
        return price.setScale(2, RoundingMode.HALF_UP).toPlainString() + " руб.";
    }
}
