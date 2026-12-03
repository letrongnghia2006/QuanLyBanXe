package com.example.sales.service;

import com.example.sales.model.entity.Vehicles;

import java.util.List;

public interface ProductService {
    // Lấy tất cả sản phẩm
    List<Vehicles> getAllProducts();

    // Tìm kiếm sản phẩm theo từ khóa (ví dụ: tên hoặc SKU)
    List<Vehicles> searchProducts(String keyword);

    // Lấy thông tin sản phẩm theo ID
    Vehicles getProductById(Long id);

    // Lấy danh sách sản phẩm theo ID danh mục
    List<Vehicles> getProductsByCategory(Long categoryId);

    // Tạo sản phẩm mới với thông tin cơ bản
    Vehicles createProduct(String sku,
                           String productName,
                           Long categoryId,
                           String color,
                           java.math.BigDecimal price,
                           Integer stockQty,
                           Boolean active);

    // Cập nhật thông tin sản phẩm theo ID
    Vehicles updateProduct(Long id,
                           String sku,
                           String productName,
                           Long categoryId,
                           String color,
                           java.math.BigDecimal price,
                           Integer stockQty,
                           Boolean active);

    // Xóa sản phẩm theo ID
    void deleteProduct(Long id);
}