package online_store_web.db.dao;

import online_store_web.db.entities.CategoryEntity;
import online_store_web.db.entities.ProductEntity;

import java.util.List;

public interface ProductDao {
    public List<ProductEntity> getAllProducts();

    public List<ProductEntity> getAllProductsByCategoryId(long categoryId);

    public void addProduct(ProductEntity product);

    public void deleteProduct(ProductEntity product);

    public void updateProduct(ProductEntity product);

    public Long countProductsByCategoryId(long categoryId);
    public ProductEntity getProduct(long id);
}
