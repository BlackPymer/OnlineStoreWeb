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

import java.util.ArrayList;
import java.util.List;

public class CatalogService {
    private final ProductDao productDao = new HibernateProductDao();
    private final CategoryDao categoryDao = new HibernateCategoryDao();

    public CategoryList getCategories() {
        try {
            List<CategoryEntity> categories = categoryDao.getAllCategories();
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
            List<ProductDto> productDtoArrayList = new ArrayList<>(products.size());
            for (ProductEntity cur : products) {
                productDtoArrayList.add(new ProductDto(cur.getId(), cur.getName(), cur.getDescription(), cur.getPrice()));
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
            return new ProductDto(productEntity.getId(), productEntity.getName(), productEntity.getDescription(), productEntity.getPrice());
        } catch (DataAccessException e) {
            throw new CatalogLoadingException(e.getMessage());
        }
    }
}
