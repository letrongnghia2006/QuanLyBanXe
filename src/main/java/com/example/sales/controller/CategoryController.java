package com.example.sales.controller;

import com.example.sales.model.entity.Category;
import com.example.sales.service.CategoryService;

import java.util.List;

public class CategoryController {
    private final CategoryService categoryService;

    // Constructor: Inject CategoryService để sử dụng các logic xử lý dữ liệu
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // Lấy toàn bộ danh sách Category
    public List<Category> getAllCategories() {
        return categoryService.getAllCategories();
    }

    // Tìm kiếm Category theo từ khóa (có thể theo tên, mã, hoặc hãng)
    public List<Category> searchCategories(String keyword) {
        return categoryService.searchCategories(keyword);
    }

    // Lấy thông tin một Category theo ID
    public Category getCategoryById(Long id) {
        return categoryService.getCategoryById(id);
    }

    // Tạo mới một Category
    // code: mã danh mục
    // name: tên danh mục
    // manufacturer: nhà sản xuất
    // active: trạng thái hoạt động (true/false)
    public Category createCategory(String code, String name, String manufacturer, boolean active) {
        return categoryService.createCategory(code, name, manufacturer, active);
    }

    // Cập nhật thông tin Category theo ID
    public Category updateCategory(Long id, String code, String name, String manufacturer, boolean active) {
        return categoryService.updateCategory(id, code, name, manufacturer, active);
    }

    // Xóa Category theo ID
    public void deleteCategory(Long id) {
        categoryService.deleteCategory(id);
    }
}