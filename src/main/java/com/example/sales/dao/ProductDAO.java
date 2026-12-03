package com.example.sales.dao;


import com.example.sales.model.entity.Vehicles;

import java.util.List;
import java.util.Optional;

public interface ProductDAO {
    // Lấy tất cả xe
    List<Vehicles> findAll();

    // Tìm xe theo ID
    Optional<Vehicles> findById(Long id);

    // Tìm xe theo mã SKU
    Optional<Vehicles> findBySku(String sku);

    // Tìm kiếm xe theo từ khóa
    List<Vehicles> searchByKeyword(String keyword);

    // Lấy danh sách xe theo danh mục
    List<Vehicles> findByCategoryId(Long categoryId);

    // Thêm mới xe
    Vehicles save(Vehicles vehicles);

    // Cập nhật xe
    Vehicles update(Vehicles vehicles);

    // Xóa xe theo ID
    void deleteById(Long id);

    // Kiểm tra mã SKU đã tồn tại chưa
    boolean existsBySku(String sku);
}