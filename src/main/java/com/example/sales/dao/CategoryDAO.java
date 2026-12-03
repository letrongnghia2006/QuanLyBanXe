package com.example.sales.dao;


import com.example.sales.model.entity.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryDAO {
    // Lấy tất cả danh mục
    List<Category> findAll();

    // Tìm danh mục theo ID
    Optional<Category> findById(Long id);

    // Tìm danh mục theo mã
    Optional<Category> findByCode(String categoryCode);

    // Tìm kiếm danh mục theo từ khóa
    List<Category> searchByKeyword(String keyword);

    // Thêm mới danh mục
    Category save(Category category);

    // Cập nhật danh mục
    Category update(Category category);

    // Xóa danh mục theo ID
    void deleteById(Long id);

    // Kiểm tra mã danh mục đã tồn tại chưa
    boolean existsByCode(String categoryCode);
}
