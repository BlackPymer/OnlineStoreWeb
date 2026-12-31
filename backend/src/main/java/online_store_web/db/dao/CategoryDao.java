package online_store_web.db.dao;

import online_store_web.db.entities.CategoryEntity;

import java.util.List;

public interface CategoryDao {
    public List<CategoryEntity> getAllCategories();
    public CategoryEntity getCategoryById(long categoryId);
    public void addCategory(CategoryEntity category);
    public void updateCategory(CategoryEntity category);
    public void deleteCategory(int categoryId);
}
