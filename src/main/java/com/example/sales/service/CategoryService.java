package com.example.sales.service;

import com.example.sales.model.entity.Category;

import java.util.List;

public interface CategoryService {

    // Lấy tất cả danh mục
    List<Category> getAllCategories();

    // Tìm danh mục theo từ khóa
    List<Category> searchCategories(String keyword);

    // Lấy danh mục theo ID
    Category getCategoryById(Long id);

    // Tạo danh mục mới
    Category createCategory(String categoryCode,
                            String categoryName,
                            String manufacturer,
                            Boolean active);

    // Cập nhật danh mục theo ID
    Category updateCategory(Long id,
                            String categoryCode,
                            String categoryName,
                            String manufacturer,
                            Boolean active);

    // Xóa danh mục theo ID
    void deleteCategory(Long id);
}
