package com.example.sales.controller;

import com.example.sales.model.entity.Vehicles;
import com.example.sales.service.ProductService;

import java.math.BigDecimal;
import java.util.List;

public class ProductController {
    private final ProductService service;

    // Constructor: Inject ProductService để xử lý logic liên quan đến sản phẩm
    public ProductController(ProductService service) {
        this.service = service;
    }

    // Lấy toàn bộ danh sách sản phẩm (Vehicles)
    public List<Vehicles> getAllProducts() {
        return service.getAllProducts();
    }

    // Tìm kiếm sản phẩm theo từ khóa (có thể theo tên, SKU, màu sắc,...)
    public List<Vehicles> searchProducts(String keyword) {
        return service.searchProducts(keyword);
    }

    // Lấy thông tin một sản phẩm theo ID
    public Vehicles getProductById(Long id) {
        return service.getProductById(id);
    }

    // Lấy danh sách sản phẩm theo danh mục (Category)
    public List<Vehicles> getByCategory(Long categoryId) {
        return service.getProductsByCategory(categoryId);
    }

    // Tạo mới một sản phẩm
// sku: mã sản phẩm
// name: tên sản phẩm
// categoryId: ID danh mục
// color: màu sắc
// price: giá bán
// qty: số lượng tồn kho
// active: trạng thái kinh doanh (true: còn bán, false: ngừng bán)
    public Vehicles createProduct(String sku, String name, Long categoryId,
                                  String color, BigDecimal price, Integer qty, boolean active) {
        return service.createProduct(sku, name, categoryId, color, price, qty, active);
    }

    // Cập nhật thông tin sản phẩm theo ID
    public Vehicles updateProduct(Long id, String sku, String name, Long categoryId,
                                  String color, BigDecimal price, Integer qty, boolean active) {
        return service.updateProduct(id, sku, name, categoryId, color, price, qty, active);
    }

    // Xóa sản phẩm theo ID
    public void deleteProduct(Long id) {
        service.deleteProduct(id);
    }
}
