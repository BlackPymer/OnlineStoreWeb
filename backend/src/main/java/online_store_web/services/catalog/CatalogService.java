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
import online_store_web.exceptions.ProductsLoadingException;
import online_store_web.exceptions.catalog.CatalogLoadingException;
import online_store_web.exceptions.catalog.ProductNotFoundException;
import online_store_web.exceptions.db.DataAccessException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CatalogService {
    private final ProductDao productDao;
    private final CategoryDao categoryDao;

    public CatalogService() {
        this(new HibernateProductDao(), new HibernateCategoryDao());
    }

    public CatalogService(ProductDao productDao, CategoryDao categoryDao) {
        this.productDao = productDao;
        this.categoryDao = categoryDao;
    }

    public CategoryList getCategories() {
        try {
            List<CategoryEntity> categories = new ArrayList<>(categoryDao.getAllCategories());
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
            List<ProductEntity> products = new ArrayList<>(productDao.getAllProductsByCategoryId(categoryId));
            products.sort(Comparator.comparing(ProductEntity::getName));
            List<ProductDto> productDtoArrayList = products.stream()
                    .map(this::toProductDto)
                    .toList();
            return new ProductList(productDtoArrayList);
        } catch (DataAccessException e) {
            throw new CatalogLoadingException(e.getMessage());
        }
    }

    public ProductList getAllProducts() {
        try {
            List<ProductEntity> products = new ArrayList<>(productDao.getAllProducts());
            products.sort(Comparator.comparing(ProductEntity::getName));
            List<ProductDto> productDtoArrayList = products.stream()
                    .map(this::toProductDto)
                    .toList();
            return new ProductList(productDtoArrayList);
        } catch (DataAccessException e) {
            throw new ProductsLoadingException(e.getMessage(), e);
        }
    }

    public boolean categoryExists(long categoryId) {
        try {
            return categoryDao.getCategoryById(categoryId) != null;
        } catch (DataAccessException e) {
            throw new CatalogLoadingException(e.getMessage());
        }
    }

    public String getCategoryName(long categoryId) {
        try {
            CategoryEntity category = categoryDao.getCategoryById(categoryId);
            if (category == null) {
                throw new ProductNotFoundException("не найдено");
            }
            return category.getName();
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

    public void updateProduct(ProductDto productDto) {
        try {
            ProductEntity entity = productDao.getProduct(productDto.id());
            if (entity == null) {
                throw new ProductNotFoundException("не найдено");
            }
            CategoryEntity category = categoryDao.getCategoryById(productDto.categoryId());
            if (category == null) {
                throw new ProductNotFoundException("категория не найдена");
            }
            entity.setName(productDto.name());
            entity.setDescription(productDto.description());
            entity.setPrice(parsePrice(productDto.priceFormatted()));
            entity.setCategory(category);
            productDao.updateProduct(entity);
        } catch (DataAccessException e) {
            throw new ProductsLoadingException(e.getMessage(), e);
        }
    }

    public long addProduct(ProductDto productDto) {
        try {
            CategoryEntity category = categoryDao.getCategoryById(productDto.categoryId());
            if (category == null) {
                throw new ProductNotFoundException("категория не найдена");
            }
            ProductEntity productEntity = new ProductEntity(
                    productDto.name(),
                    parsePrice(productDto.priceFormatted()),
                    productDto.description(),
                    category
            );
            productDao.addProduct(productEntity);
            return productEntity.getId();
        } catch (DataAccessException e) {
            throw new ProductsLoadingException(e.getMessage(), e);
        }
    }

    public void deleteProduct(long productId) {
        try {
            ProductEntity productEntity = productDao.getProduct(productId);
            if (productEntity == null) {
                throw new ProductNotFoundException("Product not found");
            }
            productDao.deleteProduct(productEntity);
        } catch (DataAccessException e) {
            throw new ProductsLoadingException(e.getMessage(), e);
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

    private BigDecimal parsePrice(String price) {
        return new BigDecimal(price.replace("руб.", "").replace(" ", "").trim());
    }
}
